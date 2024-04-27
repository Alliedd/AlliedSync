package dev.alliedd.alliedsync.sync;

import dev.alliedd.alliedsync.AlliedSync;
import dev.alliedd.alliedsync.util.SQLSetup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import xyz.pixelatedw.mineminenomi.api.events.EatDevilFruitEvent;

import java.sql.SQLException;

@Mod.EventBusSubscriber(modid= AlliedSync.MODID)
public class DevilFruitEatenCheckEvent {

    @SubscribeEvent
    public static void EatenFruit(final EatDevilFruitEvent event) throws SQLException {
        PlayerEntity player = event.getPlayer();
        SQLSetup.QueryResult queryResult= SQLSetup.executeQuery("SELECT * FROM mineminenomi WHERE uuid = '"+player.getUUID()+"';");
        SQLSetup.executeUpdate("UPDATE mineminenomi SET fruit_changed= '1' WHERE uuid = '"+player.getUUID()+"';");

    }
}
