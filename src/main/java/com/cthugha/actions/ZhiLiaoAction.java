package com.cthugha.actions;

import basemod.BaseMod;
import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.cards.cthugha.SerpentOfEden;
import com.cthugha.utils.ZhiLiaoHelper;
import com.cthugha.power.HuoZhuoLianZiPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.EntanglePower;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class ZhiLiaoAction extends AbstractGameAction {
    private static Logger logger = LogManager.getLogger(ZhiLiaoAction.class.getName());
    
    private final AbstractCard card;
    private final Runnable followUp;
//    private AbstractGameAction action;

    public ZhiLiaoAction(AbstractCard card, Runnable followUp) {
        this.card = card;
        this.followUp = followUp;
    }

    public ZhiLiaoAction(AbstractCard card, AbstractGameAction action) {
        this(card, () -> AbstractDungeon.actionManager.addToTop(action));
    }

    public void update() {
        if (ZhiLiaoHelper.canTriggerZhiLiao(this.card)) {
            this.followUp.run();

            if (!AbstractDungeon.player.hasPower(HuoZhuoLianZiPower.POWER_ID)) {
                this.addToTop(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                        new EntanglePower(AbstractDungeon.player), 0));
            }
            
            ArrayList<AbstractCard> serpentOfEdens = new ArrayList<>();
            
            // 回手所有伊甸园之蛇
            for (CardGroup group : new CardGroup[] {
                    AbstractDungeon.player.discardPile, AbstractDungeon.player.drawPile,
                    AbstractDungeon.player.exhaustPile}) {
				for (AbstractCard c : group.group)
                    if (c instanceof SerpentOfEden)
                        serpentOfEdens.add(c);
			}
            
            for (AbstractCard c : serpentOfEdens) {
                CardGroup group = null;
                if (AbstractDungeon.player.hand.contains(c))
                    group = AbstractDungeon.player.hand;
                else if (AbstractDungeon.player.discardPile.contains(c))
					group = AbstractDungeon.player.discardPile;
				else if (AbstractDungeon.player.drawPile.contains(c))
					group = AbstractDungeon.player.drawPile;
				else if (AbstractDungeon.player.exhaustPile.contains(c))
					group = AbstractDungeon.player.exhaustPile;
                else {
                    logger.warn("Card {} not found in any group", c.name);
                    continue;
                }
                
                if (group.type == CardGroup.CardGroupType.EXHAUST_PILE)
                    c.unfadeOut();
                
                boolean handIsFull = AbstractDungeon.player.hand.size() >= BaseMod.MAX_HAND_SIZE;
                
                if (handIsFull) {
                    AbstractDungeon.player.createHandIsFullDialog();
                    
                    if (group.type != CardGroup.CardGroupType.DISCARD_PILE)
                        group.moveToDiscardPile(c);
                }
                else
                    group.moveToHand(c);
			}
        }

        this.isDone = true;
    }
}
