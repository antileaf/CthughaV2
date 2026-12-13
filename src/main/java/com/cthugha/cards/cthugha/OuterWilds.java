package com.cthugha.cards.cthugha;

import basemod.BaseMod;
import com.cthugha.actions.common.ForEachYanZhiJingAction;
import com.cthugha.actions.common.BaoYanAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.unique.ExpertiseAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class OuterWilds extends AbstractCthughaCard {
    public static final String ID = CthughaHelper.makeID(OuterWilds.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Outer Wild.png";

    private static final int COST = 0;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.RARE;
    private static final CardTarget TARGET = CardTarget.NONE;

    public OuterWilds() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.magicNumber = this.baseMagicNumber = 2;
        this.damage = this.baseDamage = 20;
        this.shunRan = this.baseShunRan = 1;

        this.canBaoYan = true;
        
        this.cardsToPreview = new RevitalizingLife();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new ScryAction(this.magicNumber));
        
        this.addToBot(new BaoYanAction(this, () -> {
            this.addToTop(new ExpertiseAction(p, BaseMod.MAX_HAND_SIZE));
            
            this.addToTop(new ForEachYanZhiJingAction(orb -> {}, true));
        }));
    }

    @Override
    public void onFlare(int level) {
        if (level >= this.shunRan) {
            AbstractCard card = new RevitalizingLife();
            if (this.upgraded)
                card.upgrade();
            
            this.addToBot(new MakeTempCardInHandAction(card));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeMagicNumber(1);
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            this.initializeDescription();
            
            this.cardsToPreview.upgrade();
        }
    }
}
