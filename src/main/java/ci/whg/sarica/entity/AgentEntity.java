package ci.whg.sarica.entity;

import ci.whg.sarica.SaricaMod;
import ci.whg.sarica.entity.client.AgentRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = SaricaMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AgentEntity extends Mob implements InventoryCarrier {
    public static final String AGENT_ENTITY_ID = "agent";

    public static final RegistryObject<EntityType<AgentEntity>> AGENT_ENTITY = SaricaMod.ENTITIES
        .register(AGENT_ENTITY_ID, () -> EntityType.Builder.of(AgentEntity::new, MobCategory.CREATURE).sized(0.6f, 1.8f)
            .build(SaricaMod.MODID + ":" + AGENT_ENTITY_ID));

    @SubscribeEvent
    @SuppressWarnings("null")
    public static void newEntityAtributes(EntityAttributeCreationEvent event) {
        event.put(AGENT_ENTITY.get(), AgentEntity.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.FOLLOW_RANGE, 128).build());
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings("null")
    public static void registerRenderers(EntityAttributeCreationEvent event) {
        EntityRenderers.register(AGENT_ENTITY.get(), AgentRenderer.createFactory(true));
    }

    private SimpleContainer inventory;

    public AgentEntity(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);

        this.inventory = new SimpleContainer(36);

        setCustomNameVisible(true);
        setPersistenceRequired();
        setCanPickUpLoot(true);

        setGuaranteedDrop(EquipmentSlot.MAINHAND);
        setGuaranteedDrop(EquipmentSlot.OFFHAND);
        setGuaranteedDrop(EquipmentSlot.HEAD);
        setGuaranteedDrop(EquipmentSlot.CHEST);
        setGuaranteedDrop(EquipmentSlot.LEGS);
        setGuaranteedDrop(EquipmentSlot.FEET);
    }

    @Override
    public SimpleContainer getInventory() {
        return inventory;
    }

    @Override
    @SuppressWarnings("null")
    protected void pickUpItem(ItemEntity item) {
        var itemstack = item.getItem();
        var count = itemstack.getCount();

        var itemStack1 = this.inventory.addItem(itemstack);
        var newCount = itemStack1.getCount();

        var removed = count - newCount;

        if (removed > 0) {
            itemstack.shrink(removed);

            onItemPickup(item);
            take(item, removed);

            if (itemstack.isEmpty()) {
                item.discard();
            }
        }
    }

    @Override
    @SuppressWarnings("null")
    public boolean canTakeItem(ItemStack itemStack) {
        return this.inventory.canAddItem(itemStack);
    }

    @Override
    @SuppressWarnings("null")
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        for (EquipmentSlot equipmentslot : EquipmentSlot.values()) {
            var itemstack = getItemBySlot(equipmentslot);
            if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack)) {
                spawnAtLocation(itemstack);
                setItemSlot(equipmentslot, ItemStack.EMPTY);
            }
        }

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var itemstack = inventory.getItem(i);
            if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack)) {
                spawnAtLocation(itemstack);
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }
}
