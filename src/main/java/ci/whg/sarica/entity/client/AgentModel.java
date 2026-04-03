package ci.whg.sarica.entity.client;

import ci.whg.sarica.entity.AgentEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AgentModel extends PlayerModel<AgentEntity> {
    public AgentModel(ModelPart root, boolean slim) {
        super(root, slim);
    }
}
