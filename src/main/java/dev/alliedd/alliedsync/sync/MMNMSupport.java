package dev.alliedd.alliedsync.sync;

import dev.alliedd.alliedsync.util.SQLSetup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.fml.ModList;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.DevilFruitCapability;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.IDevilFruit;
import xyz.pixelatedw.mineminenomi.data.entity.entitystats.EntityStatsCapability;
import xyz.pixelatedw.mineminenomi.data.entity.entitystats.IEntityStats;
import xyz.pixelatedw.mineminenomi.data.entity.haki.HakiDataCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.IHakiData;
import xyz.pixelatedw.mineminenomi.init.ModCapabilities;
import xyz.pixelatedw.mineminenomi.init.ModNetwork;
import xyz.pixelatedw.mineminenomi.items.CharacterCreatorItem;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncDevilFruitPacket;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncEntityStatsPacket;
import xyz.pixelatedw.mineminenomi.packets.server.ui.SOpenCharacterCreatorScreenPacket;
import xyz.pixelatedw.mineminenomi.wypi.WyNetwork;

import java.sql.ResultSet;
import java.sql.SQLException;


public class MMNMSupport {

    public void onPlayerJoin(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("mineminenomi")) {
            SQLSetup.QueryResult queryResult= SQLSetup.executeQuery("SELECT * FROM mineminenomi WHERE uuid = '"+player.getUUID()+"';");
            ResultSet resultSet = queryResult.getResultSet();
            if (resultSet.next()) {
                String fruit_data = resultSet.getString("devil_fruit");
                String zoan_data = resultSet.getString("zoan_point");
                String race_data = resultSet.getString("race");
                String subrace_data = resultSet.getString("sub_race");
                String faction_data = resultSet.getString("faction");
                String fightingstyle_data = resultSet.getString("fighting_style");
                int cola_data = resultSet.getInt("cola");
                int maxcola_data = resultSet.getInt("max_cola");
                int loyalty_data = resultSet.getInt("loyalty");
                int ultracola_data = resultSet.getInt("ultra_cola");
                double damagemultiplier_data = resultSet.getDouble("damage_multiplier");
                long bounty_data = resultSet.getLong("bounty");
                long belly_data = resultSet.getLong("belly");
                double doriki_data = resultSet.getDouble("doriki");
                long extol_data = resultSet.getLong("extol");
                boolean hasShadow_data = resultSet.getBoolean("hasshadow");
                boolean hasHeart_data = resultSet.getBoolean("hasheart");
                boolean hasStrawdoll_data = resultSet.getBoolean("hasstrawdoll");
                boolean isInCombat_data = resultSet.getBoolean("isincombat");
                boolean isRogue_data = resultSet.getBoolean("isrogue");
                float busoHaki_data = resultSet.getFloat("buso_haki");
                float kenHaki_data = resultSet.getFloat("ken_haki");
                int hakiOveruse_data = resultSet.getInt("haki_overuse");
                IDevilFruit devilFruit = DevilFruitCapability.get(player);
                IEntityStats stats = EntityStatsCapability.get(player);
                IHakiData hakidata = HakiDataCapability.get(player);
                devilFruit.setDevilFruit(fruit_data);
                devilFruit.setZoanPoint(zoan_data);
                stats.setRace(race_data);
                stats.setSubRace(subrace_data);
                stats.setFaction(faction_data);
                stats.setFightingStyle(fightingstyle_data);
                stats.setDoriki(doriki_data);
                stats.setCola(cola_data);
                stats.setMaxCola(maxcola_data);
                stats.setLoyalty(loyalty_data);
                stats.setUltraCola(ultracola_data);
                stats.setDamageMultiplier(damagemultiplier_data);
                stats.setBounty(bounty_data);
                stats.setBelly(belly_data);
                stats.setExtol(extol_data);
                stats.setShadow(hasShadow_data);
                stats.setHeart(hasHeart_data);
                stats.setStrawDoll(hasStrawdoll_data);
                stats.setCombatMode(isInCombat_data);
                stats.setRogue(isRogue_data);
                hakidata.setBusoshokuHakiExp(busoHaki_data);
                hakidata.setKenbunshokuHakiExp(kenHaki_data);
                hakidata.setHakiOveruse(hakiOveruse_data);
                WyNetwork.sendTo(new SSyncEntityStatsPacket(player.getId(), stats), (ServerPlayerEntity)player);
                WyNetwork.sendTo(new SSyncDevilFruitPacket(player.getId(), devilFruit), (ServerPlayerEntity)player);
            }else{
                StoreFruitStats(player,true);
                StoreEntityStats(player,true);
                StoreHakiStats(player, true);
            }
        }
    }

    public void onPlayerLeave(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("mineminenomi")) {
            StoreFruitStats(player, false);
            StoreEntityStats(player, false);
            StoreHakiStats(player, false);
        }
    }

    public void StoreHakiStats(PlayerEntity player,boolean init) throws SQLException {
        IHakiData stats = HakiDataCapability.get(player);
        float busoHaki = stats.getBusoshokuHakiExp();
        float kenHaki = stats.getKenbunshokuHakiExp();
        int hakiOveruse = stats.getHakiOveruse();
        if(init) {
            SQLSetup.executeUpdate("INSERT INTO mineminenomi (uuid,buso_haki,ken_haki,haki_overuse) VALUES ('"+player.getUUID()+"','"+ busoHaki+"','"+ kenHaki+"','"+ hakiOveruse+"');");
        } else {
            SQLSetup.executeUpdate("UPDATE mineminenomi SET buso_haki = '"+ busoHaki+"',ken_haki = '"+ kenHaki+"',haki_overuse = '"+ hakiOveruse+"' WHERE uuid = '"+player.getUUID()+"';");
        }
    }
    public void StoreEntityStats(PlayerEntity player,boolean init) throws SQLException {
        IEntityStats stats = EntityStatsCapability.get(player);
        String race = stats.getRace();
        String sub_race = stats.getSubRace();
        String faction = stats.getFaction();
        String fighting_style = stats.getFightingStyle();
        double doriki = stats.getDoriki();
        int cola = stats.getCola();
        int max_cola = stats.getMaxCola();
        int loyalty = stats.getLoyalty();
        int ultra_cola = stats.getUltraCola();
        double damage_multiplier = stats.getDamageMultiplier();
        long bounty = stats.getBounty();
        long belly = stats.getBelly();
        long extol = stats.getExtol();
        boolean hasShadow = stats.hasShadow();
        boolean hasHeart = stats.hasHeart();
        boolean hasStrawdoll = stats.hasStrawDoll();
        boolean isInCombat = stats.isInCombatMode();
        boolean isRogue = stats.isRogue();

        if(init) {
            SQLSetup.executeUpdate("INSERT INTO mineminenomi (uuid,race,sub_race,faction,fighting_style,doriki,cola,max_cola,loyalty,ultra_cola,damage_multiplier,bounty,belly,extol,hasshadow,hasheart,hasstrawdoll,isincombat,isrogue) VALUES ('"+player.getUUID()+"','"+race+"','"+sub_race+"','"+faction+"','"+fighting_style+"','"+doriki+"','"+cola+"','"+max_cola+"','"+loyalty+"','"+ultra_cola+"','"+damage_multiplier+"','"+bounty+"','"+belly+"','"+extol+"','"+hasShadow+"','"+hasHeart+"','"+hasStrawdoll+"','"+isInCombat+"','"+isRogue+"');");
        } else {
            SQLSetup.executeUpdate("UPDATE mineminenomi SET race = '"+ race+"',sub_race = '"+ sub_race+"',faction = '"+ faction+"',fighting_style = '"+ fighting_style+"',doriki = '"+ doriki+"',cola = '"+ cola+"',max_cola = '"+ max_cola+"',loyalty = '"+ loyalty+"',ultra_cola = '"+ ultra_cola+"',damage_multiplier = '"+ damage_multiplier+"',bounty = '"+ bounty+"',belly = '"+ belly+"',extol = '"+ extol+"',hasshadow = '"+ hasShadow+"',hasheart = '"+ hasHeart+"',hasstrawdoll = '"+ hasStrawdoll+"',isincombat = '"+ isInCombat+"',isrogue = '"+ isRogue+"' WHERE uuid = '"+player.getUUID()+"';");
        }
    }

    public void StoreFruitStats(PlayerEntity player,boolean init) throws SQLException {
        IDevilFruit devilFruit = DevilFruitCapability.get(player);
        String fruit = devilFruit.getDevilFruit();
        String zoan = devilFruit.getZoanPoint();
        if(init) {
            SQLSetup.executeUpdate("INSERT INTO mineminenomi (uuid,devil_fruit,zoan_point) VALUES ('"+player.getUUID()+"','"+ fruit+"','"+ zoan+"');");
        } else {
            SQLSetup.executeUpdate("UPDATE mineminenomi SET devil_fruit = '"+ fruit+"',zoan_point = '"+ zoan+"' WHERE uuid = '"+player.getUUID()+"';");
        }
    }
}
