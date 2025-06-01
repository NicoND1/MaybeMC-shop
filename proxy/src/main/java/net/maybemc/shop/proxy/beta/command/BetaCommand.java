package net.maybemc.shop.proxy.beta.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.AdventureLanguagePack;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.util.TimeInputParser;
import net.maybemc.shop.common.beta.BetaAccess;
import net.maybemc.shop.common.beta.GenerateBetaAccessParameter;
import net.maybemc.shop.proxy.beta.BetaRepository;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

/**
 * @author Nico_ND1
 */
public class BetaCommand {
    private final BetaRepository betaRepository;
    private final AdventureLanguagePack languagePack;

    public BetaCommand(LanguagePack languagePack) {
        this.betaRepository = Meybee.getInstance().getProvider(BetaRepository.class);
        this.languagePack = languagePack.adventure();
    }

    public void register(@NotNull CommandManager commandManager) {
        BrigadierCommand command = create();
        commandManager.register(
            commandManager.metaBuilder(command).build(),
            command
        );
    }

    private @NotNull BrigadierCommand create() {
        return new BrigadierCommand(
            BrigadierCommand.literalArgumentBuilder("beta")
                .executes(context -> {
                    if (!(context.getSource() instanceof Player executor)) {
                        return Command.SINGLE_SUCCESS;
                    }

                    executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-usage"));
                    return Command.SINGLE_SUCCESS;
                }).then(BrigadierCommand.literalArgumentBuilder("generate")
                    .requires(source -> source.hasPermission("beta.generate"))
                    .then(BrigadierCommand.requiredArgumentBuilder("cause", StringArgumentType.string())
                        .then(BrigadierCommand.requiredArgumentBuilder("expiry", StringArgumentType.string())
                            .then(BrigadierCommand.requiredArgumentBuilder("amount", IntegerArgumentType.integer())
                                .executes(this::handleGenerate)
                            )
                        )
                    )
                ).then(BrigadierCommand.literalArgumentBuilder("claim")
                    .then(BrigadierCommand.requiredArgumentBuilder("token", StringArgumentType.string())
                        .executes(this::handleClaim)
                    )
                ).then(BrigadierCommand.literalArgumentBuilder("extend")
                    .requires(source -> source.hasPermission("beta.extend"))
                    .then(BrigadierCommand.literalArgumentBuilder("cause")
                        .then(BrigadierCommand.requiredArgumentBuilder("cause", StringArgumentType.string())
                            .then(BrigadierCommand.requiredArgumentBuilder("expiry", StringArgumentType.string())
                                .executes(this::handleExtendCause)
                            )
                        )
                    ).then(BrigadierCommand.literalArgumentBuilder("token")
                        .then(BrigadierCommand.requiredArgumentBuilder("token", StringArgumentType.string())
                            .then(BrigadierCommand.requiredArgumentBuilder("expiry", StringArgumentType.string())
                                .executes(this::handleExtendToken)
                            )
                        )
                    )
                )
        );
    }

    private int handleExtendToken(CommandContext<CommandSource> context) {
        return handleExtend(context, "token", this.betaRepository::extendAccess);
    }

    private int handleExtendCause(CommandContext<CommandSource> context) {
        return handleExtend(context, "cause", this.betaRepository::extendAccesses);
    }

    private int handleExtend(@NotNull CommandContext<CommandSource> context, @NotNull String argumentName, @NotNull BiFunction<String, Long, CompletableFuture<Void>> repositoryFunction) {
        if (!(context.getSource() instanceof Player executor)) {
            return Command.SINGLE_SUCCESS;
        }

        String input = context.getArgument(argumentName, String.class);
        String expiryRaw = context.getArgument("expiry", String.class);

        long expiry;
        try {
            expiry = convertExpiry(expiryRaw);
        } catch (NumberFormatException ignored) {
            executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-expiry-invalid"));
            return Command.SINGLE_SUCCESS;
        }

        var future = repositoryFunction.apply(input, expiry);
        handleExtendFuture(executor, future);
        return Command.SINGLE_SUCCESS;
    }

    private void handleExtendFuture(@NotNull Player player, @NotNull CompletableFuture<Void> future) {
        Futures.addCallback(future, new FutureCallback<>() {
            @Override
            public void onSuccess(Void aVoid) {
                player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-extend-success"));
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-extend-failure"));
            }
        }, 10L, TimeUnit.SECONDS);
    }

    private int handleClaim(CommandContext<CommandSource> context) {
        if (!(context.getSource() instanceof Player executor)) {
            return Command.SINGLE_SUCCESS;
        }

        String token = context.getArgument("token", String.class);
        var future = this.betaRepository.claimAccess(token, executor.getUniqueId());
        Futures.addCallback(future, new FutureCallback<>() {
            @Override
            public void onSuccess(BetaAccess claimed) {
                if (claimed == null || !claimed.getClaimer().equals(executor.getUniqueId())) {
                    executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-claim-failure"));
                    return;
                }

                executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-claim-success"));
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-claim-failure"));
            }
        }, 10L, TimeUnit.SECONDS);
        return Command.SINGLE_SUCCESS;
    }

    private int handleGenerate(CommandContext<CommandSource> context) {
        if (!(context.getSource() instanceof Player executor)) {
            return Command.SINGLE_SUCCESS;
        }

        String cause = context.getArgument("cause", String.class);
        String expiryRaw = context.getArgument("expiry", String.class);
        int amount = context.getArgument("amount", Integer.class);

        long expiry;
        try {
            expiry = convertExpiry(expiryRaw);
        } catch (NumberFormatException ignored) {
            executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-expiry-invalid"));
            return Command.SINGLE_SUCCESS;
        }

        var future = this.betaRepository.generateAccesses(new GenerateBetaAccessParameter(cause, executor.getUniqueId(), expiry, amount));
        Futures.addCallback(future, new FutureCallback<>() {
            @Override
            public void onSuccess(List<BetaAccess> betaAccesses) {
                printBetaAccesses(executor, cause, betaAccesses);
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                executor.sendMessage(languagePack.translate(executor.getUniqueId(), "beta-command-generate-failure"));
            }
        }, 10L, TimeUnit.SECONDS);
        return Command.SINGLE_SUCCESS;
    }

    private void printBetaAccesses(@NotNull Player player, @NotNull String cause, @NotNull List<BetaAccess> betaAccesses) {
        if (betaAccesses.isEmpty()) {
            player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-generate-result-empty"));
            return;
        }

        player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-generate-result-header", betaAccesses.size()));
        if (betaAccesses.size() <= 10) {
            for (BetaAccess betaAccess : betaAccesses) {
                player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-generate-result-entry", betaAccess.getToken()));
            }
        } else {
            String sqlSelect = "SELECT token FROM network.beta_access WHERE cause=" + cause;
            player.sendMessage(languagePack.translate(player.getUniqueId(), "beta-command-generate-result-entry-too-many", sqlSelect));
        }
    }

    private long convertExpiry(@NotNull String expiryRaw) {
        TimeInputParser timeInputParser = new TimeInputParser().defaultMapping();
        long timeParsed = timeInputParser.parse(expiryRaw);
        return System.currentTimeMillis() + timeParsed;
    }
}
