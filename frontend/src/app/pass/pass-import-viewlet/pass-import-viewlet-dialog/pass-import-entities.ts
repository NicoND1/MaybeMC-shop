export interface PassImportContext {
  targetPassId?: number;
  includeAnyLevels: boolean;
  levelSpecificRules: SpecificRule[];
  includeAnyRewards: boolean;
  rewardSpecificRules: SpecificRule[];
}

export function defaultContext(): PassImportContext {
  return {
    includeAnyLevels: true,
    levelSpecificRules: [],
    includeAnyRewards: true,
    rewardSpecificRules: []
  };
}

export interface SpecificRule {
  id: number;
  include: boolean;
}
