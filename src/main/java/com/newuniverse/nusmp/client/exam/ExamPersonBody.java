package com.newuniverse.nusmp.client.exam;

import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.playermodel.PlayerBody;
import com.newuniverse.nusmp.client.playermodel.PlayerLook;
import com.newuniverse.nusmp.client.playermodel.PlayerModelRegistry;
import com.newuniverse.nusmp.exam.ExamEntities;
import com.newuniverse.nusmp.exam.ExamRivalEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The people of the exam in the looks the mod has; the thing behind the wall is not drawn. */
public final class ExamPersonBody implements PlayerBody<ExamRivalEntity> {
    public static void register(EntityRenderersEvent.RegisterRenderers e) { PlayerModelRegistry.put(e, ExamEntities.PERSON.get(), new ExamPersonBody()); }

    @Override public PlayerLook look(ExamRivalEntity e) { return PlayerAssets.look(PlayerAssets.bcId(e.look())); }

    @Override public boolean visible(ExamRivalEntity e) { return !ExamRivalEntity.NOTHING.equals(e.look()); }

    @Override public boolean showName(ExamRivalEntity e, boolean vanilla, double distSqr) { return visible(e) && distSqr < 64 * 64; }
}
