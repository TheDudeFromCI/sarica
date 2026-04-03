package ci.whg.sarica.entity.client;

import ci.whg.sarica.entity.AgentEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AgentRenderer extends LivingEntityRenderer<AgentEntity, AgentModel> {
    private static final ResourceLocation STEVE_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft",
        "textures/entity/player/wide/steve.png");

    private static final ResourceLocation ALEX_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft",
        "textures/entity/player/slim/alex.png");

    private boolean slim;

    public static EntityRendererProvider<AgentEntity> createFactory(boolean slim) {
        return (ctx) -> new AgentRenderer(ctx, slim);
    }

    @SuppressWarnings("null")
    public AgentRenderer(EntityRendererProvider.Context context, boolean slim) {
        super(context, new AgentModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim),
            0.5f);
        this.slim = slim;

        addLayer(new HumanoidArmorLayer<>(this,
            new HumanoidArmorModel<>(
                context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidArmorModel<>(
                context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)),
            context.getModelManager()));

        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        addLayer(new ArrowLayer<>(context, this));
        addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        addLayer(new ElytraLayer<>(this, context.getModelSet()));
        addLayer(new BeeStingerLayer<>(this));
    }

    @Override
    @SuppressWarnings("null")
    public ResourceLocation getTextureLocation(AgentEntity agent) {
        return slim ? ALEX_TEXTURE : STEVE_TEXTURE;
    }
}
