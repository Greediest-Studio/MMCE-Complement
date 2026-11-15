package net.edwin.mmcecomplement.compat.ae;

import github.kasuminova.mmce.common.tile.MEPatternProvider;
import github.kasuminova.mmce.common.block.appeng.BlockMEPatternProvider;
import hellfirepvp.modularmachinery.common.tiles.TileSmartInterface;
import hellfirepvp.modularmachinery.common.tiles.base.TileItemBus;
import net.edwin.mmcecomplement.compat.ae.block.BlockMEDataPatternProviderII;
import net.edwin.mmcecomplement.compat.ae.tile.IMEDataPatternProvider;
import net.edwin.mmcecomplement.compat.ae.tile.TileMEDataPatternProvider;
import net.edwin.mmcecomplement.compat.ae.tile.TileMEDataPatternProviderII;
import net.edwin.mmcecomplement.tile.ItemSourceSmartInterfaceProvider;
import net.edwin.mmcecomplement.tile.TileDataItemInputHatch;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MEDataPatternProviderTest {

    @Test
    void bothDataPatternTiersExposeTheSmartInterfaceContract()
        throws Exception {
        assertTrue(MEPatternProvider.class.isAssignableFrom(
            TileMEDataPatternProvider.class));
        assertTrue(IMEDataPatternProvider.class.isAssignableFrom(
            TileMEDataPatternProvider.class));
        assertTrue(TileSmartInterface.SmartInterfaceProvider.class
            .isAssignableFrom(
                TileMEDataPatternProvider.DataPatternInterfaceProvider.class));
        assertTrue(ItemSourceSmartInterfaceProvider.class.isAssignableFrom(
            TileMEDataPatternProvider.DataPatternInterfaceProvider.class));
        assertTrue(ItemSourceSmartInterfaceProvider.class.isAssignableFrom(
            TileDataItemInputHatch.DataItemInterfaceProvider.class));
        assertEquals(TileDataItemInputHatch.class,
            TileDataItemInputHatch.class.getMethod("provideComponent")
                .getDeclaringClass());
        assertEquals(TileItemBus.class,
            TileDataItemInputHatch.class.getSuperclass());
        assertEquals(36, TileMEDataPatternProvider.PATTERN_SLOTS);
        assertEquals("mmce_complement:me_data_pattern_provider",
            TileMEDataPatternProvider.REGISTRY_NAME.toString());
        assertTrue(MEPatternProvider.class.isAssignableFrom(
            TileMEDataPatternProviderII.class));
        assertTrue(IMEDataPatternProvider.class.isAssignableFrom(
            TileMEDataPatternProviderII.class));
        assertTrue(TileSmartInterface.SmartInterfaceProvider.class
            .isAssignableFrom(
                TileMEDataPatternProviderII.DataPatternInterfaceProvider.class));
        assertEquals(144, TileMEDataPatternProviderII.PATTERN_SLOTS);
        assertEquals("mmce_complement:me_data_pattern_provider_ii",
            TileMEDataPatternProviderII.REGISTRY_NAME.toString());
        assertTrue(BlockMEPatternProvider.class.isAssignableFrom(
            BlockMEDataPatternProviderII.class));
    }

    @Test
    void exposesTheConfigurationAndGroupRoutingContract() throws Exception {
        Class<TileMEDataPatternProvider> tile =
            TileMEDataPatternProvider.class;
        Class<TileMEDataPatternProvider.DataPatternInterfaceProvider> data =
            TileMEDataPatternProvider.DataPatternInterfaceProvider.class;

        assertEquals(boolean.class, tile.getMethod("configurePattern",
            int.class, String.class, float.class).getReturnType());
        assertEquals(float.class, tile.getMethod("getPatternValue",
            int.class).getReturnType());
        assertEquals(String.class,
            tile.getMethod("getSelectedInterfaceType").getReturnType());
        assertEquals(data,
            tile.getMethod("getPrimaryDataProvider").getReturnType());
        assertEquals(data, tile.getMethod("getDataProviderForGroup",
            long.class).getReturnType());
        assertEquals(List.class,
            tile.getMethod("getAllDataProviders").getReturnType());
        assertEquals(long.class, data.getMethod("getGroupID")
            .getReturnType());
    }

}
