package com.u3coding.shaver.command;

import android.content.Context;

import com.u3coding.shaver.db.command.PointCommand;

public abstract  class BaseCommand {
     protected String configName;
    private String commandClass = "";
   public static final String WIFI = "wifi";
    public static final String SHAKE = "shake";
    public static final String BLUETEETH = "blueteeth";
    public static final String SOUND = "sound";
    public static final String AUTOLIGHT = "autolight";
    public static final String GPS = "gps";
    public static final String LIGHTLEVEL = "lightlevel";
    public static final String SOUNDLEVEL = "soundlevel";
   private int commandAction = 0;
   private PointCommand command;
   protected Context context;
    public BaseCommand(PointCommand command,Context context){
        this.command = command;
        this.context = context;
        setConfigName();
    }
    public abstract void setConfigName();
     public void handle() {
        this.commandClass = configName;
        switch (commandClass){
            case WIFI:
                commandAction = command.getWifi();
                break;
            case SHAKE:
                commandAction = command.getShake();
                break;
            case SOUND:
                commandAction = command.getSound();
                break;
            case AUTOLIGHT:
                commandAction = command.getAutolight();
                break;
            case BLUETEETH:
                commandAction = command.getBt();
                break;
            case GPS:
                commandAction = command.getGps();
                break;
            case LIGHTLEVEL:
                commandAction = command.getLightlevelsp();
                break;
             case SOUNDLEVEL:
                commandAction = command.getSoundlevelsp();
                break;
        }
        execute(commandAction);
    }

    private void execute(int action){
        switch (action){
            case 2:
                open();
                break;
            case 1:
                close();
                break;
        }
    }
    public abstract void open();
    public abstract void close();
}
