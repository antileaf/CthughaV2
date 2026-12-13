package com.cthugha.cards.cthugha;

import basemod.cardmods.RetainMod;
import basemod.helpers.CardModifierManager;
import com.cthugha.actions.ZhiLiaoAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.cards.colorless.BurnEssence;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.enums.CustomTags;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class DaysTooShort extends AbstractCthughaCard {

    public static final String ID = CthughaHelper.makeID(DaysTooShort.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Days Too Short.png";
    private static final int COST = 1;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.COMMON;
    private static final CardTarget TARGET = CardTarget.NONE;

    public DaysTooShort() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.canZhiLiao = true;
        
        this.cardsToPreview = new BurnEssence();
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        BurnEssence card = new BurnEssence();
        if (this.upgraded)
            card.upgrade();
        
        this.addToBot(new MakeTempCardInHandAction(card));
        
        this.addToBot(new ZhiLiaoAction(this, () -> {
            for (AbstractCard c : p.hand.group)
                if (c.exhaust && !c.selfRetain)
                    CardModifierManager.addModifier(c, new RetainMod());
        }));
    }
    
    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.rawDescription = UPGRADE_DESCRIPTION;
            this.initializeDescription();
            
            this.cardsToPreview.upgrade();
        }
    }
}
