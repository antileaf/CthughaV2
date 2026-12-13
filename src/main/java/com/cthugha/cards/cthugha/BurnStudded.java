package com.cthugha.cards.cthugha;

import com.cthugha.actions.unique.UpdateAllBurnStuddedAction;
import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.enums.CustomTags;
import com.cthugha.power.BurnStuddedPower;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.watcher.VigorPower;

public class BurnStudded extends AbstractCthughaCard {
    public static final String ID = CthughaHelper.makeID(BurnStudded.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Burn-Studded.png";

    private static final int COST = 0;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.UNCOMMON;
    private static final CardTarget TARGET = CardTarget.NONE;

    public BurnStudded() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.shunRan = this.baseShunRan = 0;
        this.block = this.baseBlock = 3;
        
        this.exhaust = true;
        
        this.tags.add(CustomTags.Burn_Card);
    }
    
    public void updateShunRan() {
        this.shunRan = this.baseShunRan;
        if (AbstractDungeon.player.hasPower(BurnStuddedPower.POWER_ID)) {
            this.shunRan += AbstractDungeon.player.getPower(BurnStuddedPower.POWER_ID).amount;
            this.isShunRanModified = true;
        }
    }
    
    @Override
    public void applyPowers() {
        super.applyPowers();
        
        this.updateShunRan();
    }
    
    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        for (AbstractCard card : p.hand.group)
            if (card instanceof AbstractCthughaCard && card != this &&
                    ((AbstractCthughaCard) card).shunRan != -1)
                this.addToBot(new GainBlockAction(p, p, this.block));
    }

    @Override
    public void onFlare(int level) {
        if (level >= this.shunRan) {
            BurnStudded card = new BurnStudded();
            if (this.upgraded)
                card.upgrade();
            
            this.addToBot(new MakeTempCardInHandAction(card));
            
            this.addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                    new BurnStuddedPower(AbstractDungeon.player, 1)));
            
            this.addToBot(new UpdateAllBurnStuddedAction());
            this.addToBot(new AnonymousAction(this::updateShunRan));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeBlock(1);
            this.rawDescription = UPGRADE_DESCRIPTION;
            this.initializeDescription();
        }
    }
}
