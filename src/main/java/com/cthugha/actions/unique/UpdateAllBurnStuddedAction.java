package com.cthugha.actions.unique;

import com.cthugha.cards.cthugha.BurnStudded;
import com.evacipated.cardcrawl.mod.stslib.StSLib;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.status.Burn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class UpdateAllBurnStuddedAction extends AbstractGameAction {
	public UpdateAllBurnStuddedAction() {
		this.actionType = AbstractGameAction.ActionType.POWER;
	}
	
	@Override
	public void update() {
		if (!this.isDone) {
			for (CardGroup group : new CardGroup[] {
					AbstractDungeon.player.drawPile, AbstractDungeon.player.hand,
					AbstractDungeon.player.discardPile, AbstractDungeon.player.exhaustPile}) {
				for (AbstractCard card : group.group) {
					if (card instanceof BurnStudded) {
						((BurnStudded) card).updateShunRan();
					}
				}
			}
			
			this.isDone = true;
		}
	}
}
