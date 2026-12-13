package com.cthugha.cards.cthugha;

import com.cthugha.actions.ZhiLiaoAction;
import com.cthugha.actions.common.BetterSelectCardsInHandAction;
import com.cthugha.cards.AbstractCthughaCard;
import com.cthugha.enums.AbstractCardEnum;
import com.cthugha.power.LifeburnPower;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class Watchman extends AbstractCthughaCard {

    public static final String ID = CthughaHelper.makeID(Watchman.class.getSimpleName());
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final String NAME = cardStrings.NAME;
    private static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;
    private static final String IMG_PATH = "cthughaResources/img/card/Watchman.png";
    private static final int COST = 1;
    private static final CardType TYPE = CardType.SKILL;
    private static final CardColor COLOR = AbstractCardEnum.CTHUGHA_CARD_COLOR;;
    private static final CardRarity RARITY = CardRarity.COMMON;
    private static final CardTarget TARGET = CardTarget.NONE;

    public Watchman() {
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, TYPE, COLOR, RARITY, TARGET);

        this.magicNumber = this.baseMagicNumber = 5;
        this.secondaryMagicNumber = this.baseSecondaryMagicNumber = 2;
        
        this.shunRan = this.baseShunRan = 0;
        this.canZhiLiao = true;
        this.canShining = true;
    }
    
    @Override
    public void onShining() {
        this.addToBot(new DrawCardAction(this.secondaryMagicNumber));
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
//        this.addToBot(new BetterSelectCardsInHandAction(999,
//                cardStrings.EXTENDED_DESCRIPTION[0],
//                true,
//                true,
//                card -> true,
//                cards -> {
//                    cards.forEach(card -> {
//                        p.hand.moveToDiscardPile(card);
//                        card.triggerOnManualDiscard();
//                        GameActionManager.incrementDiscard(false);
//                    });
//                },
//                false));
        
        this.addToBot(new ZhiLiaoAction(this, () -> {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters)
                for (int i = 0; i < 2; i++)
                    CthughaHelper.addToBuffer(new ApplyPowerAction(monster,
                            p, new LifeburnPower(monster, this.magicNumber)));
            
            CthughaHelper.commitBuffer();
        }));
        
        if (this.shiningCheck())
            this.onShining();
    }
    
    @Override
    public void onFlare(int level) {
        if (level >= this.shunRan)
            this.addToBot(new BetterSelectCardsInHandAction(999,
                    cardStrings.EXTENDED_DESCRIPTION[0],
                    true,
                    true,
                    card -> true,
                    cards -> {
                        cards.forEach(card -> {
                            AbstractDungeon.player.hand.moveToDiscardPile(card);
                            card.triggerOnManualDiscard();
                            GameActionManager.incrementDiscard(false);
                        });
                    },
                    false));
    }
    
    @Override
    public boolean skipFlareSelection() {
		return true;
	}
    
    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeMagicNumber(2);
            this.initializeDescription();
        }
    }
}
