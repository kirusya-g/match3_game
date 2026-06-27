package match3.galat.utils;

import match3.galat.engine.Match3Engine;
import match3.galat.engine.memento.GameSnapshot;

import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;

//AutoSaveManager – automaticky ukladá stav hry v pravidelných intervaloch.
public class AutoSaveManager {
    private static final String AUTOSAVE_FILE = "autosave.ser";
    private final Match3Engine engine;
    private final Thread autoSaveThread;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final int intervalSeconds;

    public AutoSaveManager(Match3Engine engine, int intervalSeconds) {
        this.engine = engine;
        this.intervalSeconds = intervalSeconds;
        this.autoSaveThread = new Thread(this::autoSaveLoop, "AutoSaveThead");
        this.autoSaveThread.setDaemon(true);
    }
    /**
     * Spustí automatické ukladanie.
     */
    public void start(){
        running.set(true);
        autoSaveThread.start();
        GameLogger.info("AutoSaveManager started ( " + intervalSeconds + " s)");
    }
    /**
     * Zastaví automatické ukladanie.
     */

    public void stop(){
        running.set(false);
        autoSaveThread.interrupt();
        GameLogger.info("AutoSaveManager stopped");
    }
    /**
     * Hlavná slučka – v pravidelných intervaloch ukladá stav.
     */
    private void autoSaveLoop(){
        while (running.get()) {
            try {
                Thread.sleep(intervalSeconds * 1000L);
                saveSnapshot();
            } catch (InterruptedException e){
                GameLogger.debug("AutoSaveLoop interrupted");
                break;
            }
        }
    }
    /**
     * Uloží aktuálny stav hry do súboru.
     */

    private void saveSnapshot(){
        synchronized (engine){
            try {
                GameSnapshot snapshot = engine.createSnapshot();
                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(AUTOSAVE_FILE))){
                    oos.writeObject(snapshot);
            }
                GameLogger.debug("AutoSave completed");
            } catch (Exception e){
                GameLogger.error("AutoSave failed: " + e.getMessage());
            }
        }
    }
    /**
     * Načíta uložený snímok zo súboru.
     */
    public static GameSnapshot loadSnapshot(){
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(AUTOSAVE_FILE))) {
            return (GameSnapshot) ois.readObject();
        } catch (Exception e) {
            GameLogger.debug("AutoSave failed: " + e.getMessage());
            return null;
        }
    }
}
