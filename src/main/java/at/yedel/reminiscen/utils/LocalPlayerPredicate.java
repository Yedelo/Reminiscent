package at.yedel.reminiscent.utils;



import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;



public class LocalPlayerPredicate {
    public static final RenderStateDataKey<Boolean> LOCAL_PLAYER_KEY = RenderStateDataKey.create(() -> "Reminiscent local player predicate");

    public static void setFor(HumanoidRenderState state, Entity entity) {
        state.setData(LOCAL_PLAYER_KEY, entity instanceof LocalPlayer);
    }

    public static boolean isLocalPlayer(HumanoidRenderState state) {
        return state.getDataOrDefault(LOCAL_PLAYER_KEY, false);
    }
}
