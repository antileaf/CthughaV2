package com.cthugha.actions.common;

import com.cthugha.actions.utils.AnonymousAction;
import com.cthugha.orbs.FireVampire;
import com.cthugha.utils.CthughaHelper;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.defect.RemoveNextOrbAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.orbs.AbstractOrb;

import java.util.function.Consumer;

public class ForEachYanZhiJingAction extends AbstractGameAction {
    private final Consumer<AbstractOrb> callback;
    private final boolean remove;

    public ForEachYanZhiJingAction(Consumer<AbstractOrb> callback, boolean remove) {
        this.callback = callback;
        this.remove = remove;
    }

    @Override
    public void update() {
        if (!this.isDone) {
            AbstractDungeon.player.orbs.stream()
                    .filter(orb -> orb instanceof FireVampire)
                    .forEach(orb ->
                            CthughaHelper.addToBuffer(new AnonymousAction(() -> {
                                this.callback.accept(orb);
                                if (this.remove) {
                                    AbstractDungeon.actionManager.addToTop(
                                            new RemoveSpecificOrbAction(orb));
                                }
                    })));
            
            CthughaHelper.commitBuffer();
        }

        this.isDone = true;
    }
}
