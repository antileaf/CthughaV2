package com.cthugha.cards.cthugha;

import com.cthugha.actions.unique.UpdateAllBurnStuddedAction;
import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.power.BurnStuddedPower;
import com.cthugha.power.JadeCandlePower;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class JadeCandle extends AbstractCthughaCard {
    public static final String ID = CthughaHelper.makeID(JadeCandle.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Jade Candle.png";

    private static final int COST = 1;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.UNCOMMON;
    private static final CardTarget TARGET = CardTarget.NONE;

    public JadeCandle() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.shunRan = this.baseShunRan = 1;
        this.canShining = true;
        
        this.exhaust = true;
    }
    
    private void triggerAllShiningEffectsInHand(boolean exceptThis) {
        for (AbstractCard card : AbstractDungeon.player.hand.group)
            if (card instanceof AbstractCthughaCard &&
                    ((AbstractCthughaCard) card).canShining &&
                    !(exceptThis && card == this))
                ((AbstractCthughaCard) card).onShining();
    }
    
    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new ApplyPowerAction(p, p, new JadeCandlePower(p)));
        
        this.addToBot(new AnonymousAction(() -> {
            this.triggerAllShiningEffectsInHand(false);
        }));
        
        if (this.shiningCheck())
            this.onShining();
    }
    
    @Override
    public void onShining() {
        this.addToBot(new AnonymousAction(() -> {
            this.triggerAllShiningEffectsInHand(true);
        }));
    }

    @Override
    public void onFlare(int level) {
        if (level >= this.shunRan) {
            CthughaHelper.addToBuffer(new ApplyPowerAction(AbstractDungeon.player,
                    AbstractDungeon.player, new JadeCandlePower(AbstractDungeon.player)));
            
            CthughaHelper.addToBuffer(new AnonymousAction(() -> {
                this.triggerAllShiningEffectsInHand(false);
            }));
            
            CthughaHelper.commitBuffer();
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.exhaust = false;
            this.rawDescription = UPGRADE_DESCRIPTION;
            this.initializeDescription();
        }
    }
}
