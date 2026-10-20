/*
 * PP 系统已取消（用户 2026-09-27）：本作改用洛克能量条，PP 单项补剂不再生效。
 */
{
    use(battle, pokemon, itemId, data) {
        battle.add("-message", "本作没有 PP，药剂无效（能量请用「聚能」回复）。");
    }
}
