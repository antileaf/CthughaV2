package com.cthugha.cards.cthugha;

import basemod.BaseMod;
import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.cards.colorless.BurnEssence;
import com.cthugha.cards.colorless.ZhuoShangDaJi;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.enums.CustomTags;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class IntercalateBurn extends AbstractCthughaCard {

    public static final String ID = CthughaHelper.makeID(IntercalateBurn.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Intercalate Burn.png";
    private static final int COST = 1;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.RARE;
    private static final CardTarget TARGET = CardTarget.NONE;
    
    private int counter;

    public IntercalateBurn() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);
        
        this.magicNumber = this.baseMagicNumber = 3;
        this.counter = this.magicNumber;

        this.tags.add(CustomTags.Burn_Card);
        
        this.cardsToPreview = new BurnEssence();
    }
    
    private void updateCounterDisplay() {
        if (CthughaHelper.isInBattle() && (AbstractDungeon.player.drawPile.contains(this) ||
                AbstractDungeon.player.discardPile.contains(this) ||
                AbstractDungeon.player.hand.contains(this) ||
                AbstractDungeon.player.exhaustPile.contains(this))) {
            this.rawDescription =
                    (this.upgraded ? cardStrings.UPGRADE_DESCRIPTION : cardStrings.DESCRIPTION) +
                    String.format(cardStrings.EXTENDED_DESCRIPTION[
                            cardStrings.EXTENDED_DESCRIPTION.length > 1 && this.counter > 1 ? 1 : 0], this.counter);
        }
        else
            this.rawDescription = this.upgraded ? cardStrings.UPGRADE_DESCRIPTION : cardStrings.DESCRIPTION;
        
        this.initializeDescription();
    }
    
    private void returnToHand() {
        this.counter = this.magicNumber;
        this.updateCounterDisplay();
        
        if (AbstractDungeon.player.hand.contains(this))
            return;
        
        if (AbstractDungeon.player.hand.size() < BaseMod.MAX_HAND_SIZE) {
            if (AbstractDungeon.player.drawPile.contains(this))
                AbstractDungeon.player.drawPile.moveToHand(this);
            else if (AbstractDungeon.player.discardPile.contains(this))
                AbstractDungeon.player.discardPile.moveToHand(this);
            else if (AbstractDungeon.player.exhaustPile.contains(this)) {
                this.unfadeOut();
                AbstractDungeon.player.exhaustPile.moveToHand(this);
            }
        }
        else {
            AbstractDungeon.player.createHandIsFullDialog();
            
            if (AbstractDungeon.player.drawPile.contains(this))
                AbstractDungeon.player.drawPile.moveToDiscardPile(this);
            else if (AbstractDungeon.player.exhaustPile.contains(this)) {
                this.unfadeOut();
                AbstractDungeon.player.exhaustPile.moveToDiscardPile(this);
            }
        }
    }
    
    // Called in FlareAction
    public void onTriggeredFlare() {
        this.counter--;
        this.updateCounterDisplay();
        
        if (this.counter <= 0)
            this.addToBot(new AnonymousAction(this::returnToHand));
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        BurnEssence card = new BurnEssence();
        if (this.upgraded)
            card.upgrade();
        
        this.addToBot(new MakeTempCardInHandAction(card));
    }
    
    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
//            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
//            this.initializeDescription();
            this.updateCounterDisplay();
            
            this.cardsToPreview.upgrade();
        }
    }
}
