package lareira.biomassa;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

/**
 * Pelota de Biomassa do Create Crafts & Additions queimando como um balde de lava (20000 ticks),
 * a pedido do dono (era 6400). O C&A fixa o valor no codigo (BiomassPelletItem.getBurnTime), entao
 * o data map de combustivel nao pega; o evento do NeoForge roda depois do valor do item e vale para
 * a fornalha, o Blaze Burner do Create e qualquer outro bloco que use ItemStack.getBurnTime.
 * O Bloco de Biomassa (9 pelotas) acompanha: 9 x 20000.
 * O resto do mod (receitas e a queima da Biomassa) e so dados, em recursos/data.
 */
@Mod("lareira_biomassa")
public final class LareiraBiomassa {
    private static final int BALDE_DE_LAVA = 20000;
    private static final ResourceLocation PELOTA = ResourceLocation.fromNamespaceAndPath("createaddition", "biomass_pellet");
    private static final ResourceLocation BLOCO = ResourceLocation.fromNamespaceAndPath("createaddition", "biomass_pellet_block");

    public LareiraBiomassa() {
        NeoForge.EVENT_BUS.addListener(LareiraBiomassa::queima);
    }

    private static void queima(FurnaceFuelBurnTimeEvent evento) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(evento.getItemStack().getItem());
        if (PELOTA.equals(id)) {
            evento.setBurnTime(BALDE_DE_LAVA);
        } else if (BLOCO.equals(id)) {
            evento.setBurnTime(9 * BALDE_DE_LAVA);
        }
    }
}
