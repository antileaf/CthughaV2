package com.cthugha.patches.cards.unique;

import com.cthugha.power.LifeburnPower;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;

@SuppressWarnings("unused")
public class HeiYanPowerPercentagePatch {
	@SpirePatch(clz = AbstractPlayer.class, method = "onVictory", paramtypez = {})
	public static class OnVictoryPatch {
		public static void Postfix(AbstractPlayer _inst) {
			LifeburnPower.percentage = LifeburnPower.BASE_PERCENTAGE;
		}
	}
}
