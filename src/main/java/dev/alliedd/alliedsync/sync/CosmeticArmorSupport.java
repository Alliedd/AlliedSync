package dev.alliedd.alliedsync.sync;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.alliedd.alliedsync.util.LocalJsonUtil;
import dev.alliedd.alliedsync.util.SQLSetup;
import lain.mods.cos.api.CosArmorAPI;
import lain.mods.cos.api.inventory.CAStacksBase;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.JsonToNBT;
import net.minecraftforge.fml.ModList;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class CosmeticArmorSupport {

    public void onPlayerJoin(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("cosmeticarmorreworked")) {
            CAStacksBase itemHandler = CosArmorAPI.getCAStacks(player.getUUID());
            SQLSetup.QueryResult queryResult=SQLSetup.executeQuery("SELECT cosarmor_item FROM cosmeticarmor WHERE uuid = '"+player.getUUID()+"'");
            ResultSet resultSet = queryResult.getResultSet();
            if(resultSet.next()) {
                String cos_data=resultSet.getString("cosarmor_item");
                if(cos_data.length()>2) {
                    Map<Integer, String> cosarmor = LocalJsonUtil.StringToEntryMap(cos_data);
                        for (int i = 0; i < itemHandler.getSlots(); i++) {
                            try {
                                if (cosarmor.get(i) == null){
                                    itemHandler.setStackInSlot(i,ItemStack.EMPTY);
                                }else{
                                    itemHandler.setStackInSlot(i, ItemStack.of(JsonToNBT.parseTag(cosarmor.get(i).replace("|", ",").replace("^","\"").replace("<","{").replace(">","}").replace("~", "'"))));
                                }

                            } catch (CommandSyntaxException e) {
                                throw new RuntimeException(e);
                            }
                        }
                }
                resultSet.close();
                queryResult.getConnection().close();
            }else{
                StoreCosmetics(player,true);
            }
        }
    }

    public void onPlayerLeave(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("cosmeticarmorreworked")) {
           StoreCosmetics(player, false);
        }
    }

    public void StoreCosmetics(PlayerEntity player,boolean init) throws SQLException {
        CAStacksBase handler = CosArmorAPI.getCAStacks(player.getUUID());
        Map<Integer, String> cosarmor = new HashMap<>();
            for (int i = 0; i < handler.getSlots(); i++) {
                if (handler.getStackInSlot(i).isEmpty()) {
                    handler.setStackInSlot(i, Items.AIR.getDefaultInstance());
                    cosarmor.put(i, handler.getStackInSlot(i).serializeNBT().toString().replace(",","|").replace("\"","^").replace("{","<").replace("}",">").replace("'","~"));
                }
                if (!handler.getStackInSlot(i).isEmpty()) {
                    cosarmor.put(i, handler.getStackInSlot(i).serializeNBT().toString().replace(",","|").replace("\"","^").replace("{","<").replace("}",">").replace("'","~"));
                }
            }
        if(init) {
            SQLSetup.executeUpdate("INSERT INTO cosmeticarmor (uuid,cosarmor_item) VALUES ('"+player.getUUID()+"','"+ cosarmor+"');");
        } else {
            SQLSetup.executeUpdate("UPDATE cosmeticarmor SET cosarmor_item = '"+ cosarmor+"' WHERE uuid = '"+player.getUUID()+"';");
        }
    }
}
