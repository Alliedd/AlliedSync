package dev.alliedd.alliedsync.sync;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.alliedd.alliedsync.util.LocalJsonUtil;
import dev.alliedd.alliedsync.util.SQLSetup;
import net.mcreator.kimetsunoyaiba.KimetsunoyaibaModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.util.Direction;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;
import xyz.pixelatedw.mineminenomi.data.entity.haki.HakiDataCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.IHakiData;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class KimetsuSupport {

    public void onPlayerJoin(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("kimetsunoyaiba")) {
        }
    }

    public void onPlayerLeave(PlayerEntity player) throws SQLException {
        if (ModList.get().isLoaded("kimetsunoyaiba")) {
           StoreKimetsuData(player, false);
        }
    }

    public void StoreKimetsuData(PlayerEntity player,boolean init) throws SQLException {
        KimetsunoyaibaModVariables.PlayerVariables variables = (KimetsunoyaibaModVariables.PlayerVariables) Minecraft.getInstance().player.getCapability(KimetsunoyaibaModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).orElse(new KimetsunoyaibaModVariables.PlayerVariables());
        double recieveDamage = variables.player_receiveDamage;
        double usedBreathingNum = variables.player_usedBreathingNum;
        double nichirinColor = variables.player_nichirincolor;
        boolean trainingStone = variables.training_stone;
        boolean trainingSerpent = variables.training_serpent;
        boolean trainingLove = variables.training_love;
        boolean trainingWind = variables.training_wind;
        boolean trainingWater = variables.training_water;
        boolean trainingInsect = variables.training_insect;
        boolean trainingFlame = variables.training_flame;
        boolean trainingSound = variables.training_sound;
        boolean trainingMist= variables.training_mist;
        double mode = variables.mode;

        if(init) {
            //SQLSetup.executeUpdate("INSERT INTO curios (uuid,curios_item) VALUES ('"+player.getUUID()+"','"+ curios+"');");
        } else {
            //SQLSetup.executeUpdate("UPDATE curios SET curios_item = '"+ curios+"' WHERE uuid = '"+player.getUUID()+"';");
        }
    }
}
