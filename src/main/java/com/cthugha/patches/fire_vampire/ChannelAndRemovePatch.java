package com.cthugha.patches.fire_vampire;

import com.cthugha.cards.cthugha.Chixiao;
import com.cthugha.orbs.FireVampire;
import com.cthugha.power.XingYunPower;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.orbs.EmptyOrbSlot;
import com.megacrit.cardcrawl.powers.AbstractPower;

@SuppressWarnings("unused")
public class ChannelAndRemovePatch {
	@SpirePatch(clz = AbstractPlayer.class, method = "channelOrb",
			paramtypez = {AbstractOrb.class})
	public static class ChannelPatch {
		@SpirePrefixPatch
		public static void Prefix(AbstractPlayer _inst, AbstractOrb orbToSet) {
			if (_inst.maxOrbs > 0 && orbToSet instanceof FireVampire)
				Chixiao.updateAll();
		}
	}
	
	@SpirePatch(clz = AbstractPlayer.class, method = "removeNextOrb", paramtypez = {})
	public static class RemoveNextOrbPatch {
		@SpirePrefixPatch
		public static void Prefix(AbstractPlayer _inst) {
			AbstractOrb orb = _inst.orbs.isEmpty() ? null : _inst.orbs.get(0);
			if (orb != null && !(orb instanceof EmptyOrbSlot)) {
				Chixiao.updateAll();
				GameActionManagerPatch.Fields.orbsRemovedThisCombat
						.get(AbstractDungeon.actionManager).add(orb);
			}
		}
		
		@SpirePostfixPatch
		public static void Postfix(AbstractPlayer _inst) {
			if (AbstractDungeon.player.hasPower(XingYunPower.POWER_ID)) {
				AbstractPower power = AbstractDungeon.player.getPower(XingYunPower.POWER_ID);
				AbstractDungeon.actionManager.addToBottom(new DamageRandomEnemyAction(
						new DamageInfo(AbstractDungeon.player, power.amount, DamageInfo.DamageType.THORNS),
						AbstractGameAction.AttackEffect.NONE));
			}
		}
	}
}
