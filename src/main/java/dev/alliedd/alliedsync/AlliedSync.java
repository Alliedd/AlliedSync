package dev.alliedd.alliedsync;

import dev.alliedd.alliedsync.sync.DevilFruitEatenCheckEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import dev.alliedd.alliedsync.config.SQLConfig;
import dev.alliedd.alliedsync.sync.VanillaSync;
import dev.alliedd.alliedsync.util.SQLSetup;

import java.sql.SQLException;

@Mod(AlliedSync.MODID)
public class AlliedSync
{
    public static final String MODID = "alliedsync";
    public AlliedSync()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SQLConfig.COMMON_CONFIG);
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
        if (ModList.get().isLoaded("mineminenomi")) {
            MinecraftForge.EVENT_BUS.register(DevilFruitEatenCheckEvent.class);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        VanillaSync.register();
    }

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) throws SQLException {
        SQLSetup.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + SQLConfig.DATABASE_NAME.get() + "`",1);

        SQLSetup.executeUpdate("CREATE TABLE IF NOT EXISTS player_data (uuid CHAR(36) NOT NULL," +
                "inventory MEDIUMBLOB,armor BLOB,advancements BLOB,enderchest MEDIUMBLOB," +
                "xp int DEFAULT NULL,food_level int DEFAULT NULL,health int DEFAULT NULL,online tinyint(1) DEFAULT NULL, last_server int DEFAULT NULL, PRIMARY KEY (uuid));");

        SQLSetup.executeUpdate("CREATE TABLE IF NOT EXISTS server_info (`id` INT NOT NULL,`enable` boolean NOT NULL,`last_update` BIGINT NOT NULL,PRIMARY KEY (`id`));");

        long current = System.currentTimeMillis();

        SQLSetup.executeUpdate("INSERT INTO server_info(id,enable,last_update) " +
                "VALUES(" + SQLConfig.SERVER_ID.get() + ",true," + current + ") " +
                "ON DUPLICATE KEY UPDATE id= " + SQLConfig.SERVER_ID.get() +",enable = 1," +
                "last_update=" + current + ";");

        SQLSetup.executeUpdate("UPDATE server_info SET enable= 1 WHERE id= "+ SQLConfig.SERVER_ID.get());

        if(ModList.get().isLoaded("curios")) {
            SQLSetup.executeUpdate("CREATE TABLE IF NOT EXISTS curios (uuid CHAR(36) NOT NULL,curios_item BLOB, PRIMARY KEY (uuid))");
        }
        if(ModList.get().isLoaded("cosmeticarmorreworked")) {
            SQLSetup.executeUpdate("CREATE TABLE IF NOT EXISTS cosmeticarmor (uuid CHAR(36) NOT NULL,cosarmor_item BLOB, PRIMARY KEY (uuid))");
        }
        if(ModList.get().isLoaded("mineminenomi")) {
            SQLSetup.executeUpdate("CREATE TABLE IF NOT EXISTS mineminenomi (uuid CHAR(36) NOT NULL,devil_fruit BLOB,zoan_point BLOB,race BLOB,sub_race BLOB,faction BLOB,fighting_style BLOB,doriki DOUBLE,cola int,max_cola int,loyalty int,ultra_cola int,damage_multiplier DOUBLE,bounty BIGINT,belly BIGINT,extol BIGINT,hasshadow BLOB,hasheart BLOB,hasstrawdoll BLOB,isincombat BLOB,isrogue BLOB,buso_haki FLOAT,ken_haki FLOAT,haki_overuse int,fruit_changed tinyint(1) DEFAULT NULL, PRIMARY KEY (uuid))");
        }
    }
}
