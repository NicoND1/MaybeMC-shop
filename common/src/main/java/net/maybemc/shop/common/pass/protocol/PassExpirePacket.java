package net.maybemc.shop.common.pass.protocol;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.protocol.Packet;
import net.maybemc.meybee.api.protocol.PacketContext;
import net.maybemc.meybee.api.protocol.exception.PacketReadWriteException;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PassExpirePacket extends Packet {
    private int id;

    @Override
    public void write(PacketContext ctx) throws PacketReadWriteException {
        ctx.writeInt(this.id);
    }

    @Override
    public void read(PacketContext ctx) throws PacketReadWriteException {
        this.id = ctx.readInt();
    }
}
