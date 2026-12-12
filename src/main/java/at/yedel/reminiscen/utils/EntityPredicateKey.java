package at.yedel.reminiscen.utils;



import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;



public class EntityPredicateKey {
    public static final RenderStateDataKey<Boolean> LOCAL_PLAYER_KEY = RenderStateDataKey.create(() -> "Reminiscen local player predicate");
}
