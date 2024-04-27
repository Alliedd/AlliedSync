package dev.alliedd.alliedsync.sync;

import dev.alliedd.alliedsync.util.SQLSetup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraftforge.fml.ModList;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCategory;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.helpers.AbilityHelper;
import xyz.pixelatedw.mineminenomi.api.helpers.DevilFruitHelper;
import xyz.pixelatedw.mineminenomi.data.entity.ability.AbilityDataCapability;
import xyz.pixelatedw.mineminenomi.data.entity.ability.IAbilityData;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.DevilFruitCapability;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.IDevilFruit;
import xyz.pixelatedw.mineminenomi.data.entity.entitystats.EntityStatsCapability;
import xyz.pixelatedw.mineminenomi.data.entity.entitystats.IEntityStats;
import xyz.pixelatedw.mineminenomi.data.entity.haki.HakiDataCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.IHakiData;
import xyz.pixelatedw.mineminenomi.init.ModValues;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncAbilityDataPacket;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncDevilFruitPacket;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncEntityStatsPacket;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncHakiDataPacket;
import xyz.pixelatedw.mineminenomi.wypi.WyHelper;
import xyz.pixelatedw.mineminenomi.wypi.WyNetwork;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;


public class MMNMSupport {

    public void onPlayerJoin(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("mineminenomi")) {
            SQLSetup.QueryResult queryResult= SQLSetup.executeQuery("SELECT * FROM mineminenomi WHERE uuid = '"+player.getUUID()+"';");
            ResultSet resultSet = queryResult.getResultSet();
            if (resultSet.next()) {
                boolean fruitChanged = resultSet.getBoolean("fruit_changed");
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
                IEntityStats entityStats = EntityStatsCapability.get(player);
                IAbilityData abilityData = AbilityDataCapability.get(player);
                IHakiData hakiData = HakiDataCapability.get(player);
                Item fruit = DevilFruitHelper.getDevilFruitItem(fruit_data);
                devilFruit.setDevilFruit(fruit_data);
                if (fruitChanged) {
                    abilityData.clearUnlockedAbilities(AbilityCategory.DEVIL_FRUITS.isPartofCategory());
                   SQLSetup.executeUpdate("UPDATE mineminenomi SET fruit_changed= '0' WHERE uuid = '"+player.getUUID()+"';");
                }
                if (fruit instanceof AkumaNoMiItem) {
                    for (AbilityCore core : ((AkumaNoMiItem) fruit).getAbilities()) {
                        if (!AbilityHelper.verifyIfAbilityIsBanned(core) && !abilityData.hasUnlockedAbility(core)) {
                            abilityData.addUnlockedAbility(core);
                        }
                    }
                }
                devilFruit.setZoanPoint(zoan_data);
                entityStats.setRace(race_data);
                entityStats.setSubRace(subrace_data);
                entityStats.setFaction(faction_data);
                entityStats.setFightingStyle(fightingstyle_data);
                entityStats.setDoriki(doriki_data);
                entityStats.setCola(cola_data);
                entityStats.setMaxCola(maxcola_data);
                entityStats.setLoyalty(loyalty_data);
                entityStats.setUltraCola(ultracola_data);
                entityStats.setDamageMultiplier(damagemultiplier_data);
                entityStats.setBounty(bounty_data);
                entityStats.setBelly(belly_data);
                entityStats.setExtol(extol_data);
                entityStats.setShadow(hasShadow_data);
                entityStats.setHeart(hasHeart_data);
                entityStats.setStrawDoll(hasStrawdoll_data);
                entityStats.setCombatMode(isInCombat_data);
                entityStats.setRogue(isRogue_data);
                hakiData.setBusoshokuHakiExp(busoHaki_data);
                hakiData.setKenbunshokuHakiExp(kenHaki_data);
                hakiData.setHakiOveruse(hakiOveruse_data);

                WyNetwork.sendTo(new SSyncEntityStatsPacket(player.getId(), entityStats), player);
                WyNetwork.sendTo(new SSyncDevilFruitPacket(player.getId(), devilFruit), player);
                WyNetwork.sendTo(new SSyncAbilityDataPacket(player.getId(), abilityData), player);
                WyNetwork.sendTo(new SSyncHakiDataPacket(player.getId(), hakiData), player);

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
