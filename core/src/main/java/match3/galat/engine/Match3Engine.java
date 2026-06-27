package match3.galat.engine;

import java.util.EnumMap;
import java.util.Random;
import java.util.Set;
import java.util.Stack;

import com.badlogic.gdx.Game;
import match3.galat.engine.events.*;
import java.util.ArrayList;
import java.util.List;

import match3.galat.engine.exceptions.InvalidSwapException;
import match3.galat.engine.memento.GameSnapshot;
import match3.galat.utils.GameLogger;
import match3.galat.engine.Bonus;
import match3.galat.engine.BombBonus;
import match3.galat.engine.RowBonus;
import match3.galat.engine.ColumnBonus;
import match3.galat.engine.memento.MementoGame;
import match3.galat.utils.Result;

/**
 * Hlavný herný engine, ktorý riadi logiku hry Match3.
 */
public class Match3Engine {
    private final Board board;
    private final GameConfig cfg;
    private final Random rnd = new Random();
    private final MatchDetector detector = new MatchDetector();
    private Stack<MementoGame> history = new Stack<>();
    private List<GameEventListener> listeners = new ArrayList<>();

    private final EnumMap<GemType, Integer> collected = new EnumMap<>(GemType.class);

    private int score = 0;
    private int movesLeft;
    private boolean gameFinished = false;

    // Inicializuje engine s konfiguráciou a náhodne vyplní dosku
    public Match3Engine(GameConfig cfg) {
        System.out.println("Match3Engine created with config: " + cfg.rows + "x" + cfg.cols);
        GameLogger.info("Match3Engine created with config: " + cfg.rows + "x" + cfg.cols);
        this.cfg = cfg;
        this.board = new Board(cfg.rows,  cfg.cols);
        this.movesLeft = cfg.maxMoves;

        for (GemType t : GemType.values()){
            collected.put(t, 0);
        }

        board.fillRandomNoInitialMatches(cfg.allowedTypes, rnd);
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    private void notifyGameEvent(GameEventType type) {
        GameEvent event = new GameStateEvent(type, score, movesLeft, new EnumMap<>(collected), isWin(), isLose());
        for (GameEventListener l : listeners) {
            l.onGameEvent(event);
        }
    }

    public void saveState(){
        history.push(new MementoGame(board, score, movesLeft, collected));
    }

    // Vráti hernú dosku
    public Board getBoard() {
        return board;
    }

    // Vráti aktuálne skóre
    public int getScore() {
        return score;
    }

    // Vráti počet zostávajúcich ťahov
    public int getMovesLeft() {
        return movesLeft;
    }

    // Vráti herný cieľ
    public Goal getGoal(){
        return cfg.goal;
    }

    // Vráti počet zozbieraných drahokamov daného typu
    public int getCollectedCount(GemType type){
        return collected.getOrDefault(type, 0);
    }

    // Skontroluje či hráč vyhral
    public boolean isWin(){
        return cfg.goal.isSatisfied(this);
    }

    // Skontroluje či hráč prehral
    public boolean isLose(){
        return movesLeft <= 0 && !isWin();
    }

    // Skontroluje či je hra ukončená
    public boolean isGameFinished() {
        return gameFinished || isWin() || isLose();
    }

    // Pokúsi sa vymeniť dva drahokamy a spustí kaskády ak vznikli zhody
    public Result<Boolean> trySwap(Pos a, Pos b) throws InvalidSwapException {

        GameLogger.debug("Try swap from (" + a.r + ", " + a.c + ", " + b.r + ", " + b.c + ")");

        Gem gemA = board.get(a.r, a.c);
        Gem gemB = board.get(b.r, b.c);

        if (gemA instanceof Bonus || gemB instanceof Bonus) {
            Bonus bonus = (gemA instanceof Bonus) ? (Bonus) gemA : (Bonus) gemB;
            Pos bonusPos = (gemA instanceof Bonus) ? a : b;
            Pos otherPos = (gemB instanceof Bonus) ? b : a;

            bonus.activate(board, bonusPos);

            board.set(bonusPos.r, bonusPos.c, null);

            applyGravity();
            refillTop();

            movesLeft--;
            notifyGameEvent(GameEventType.MOVES_CHANGED);
            resolveCascades();
            return Result.success(true);
        }

        if(isGameFinished()){
            System.out.println("Game finished");
            return Result.success(false);
        }

        if(isWin()){
            System.out.println("You already won!");
            return Result.success(false);        }

        if(movesLeft <= 0){
            System.out.println("No moves left!");
            return Result.success(false);        }

        if(!board.inBounds(a.r, a.c) || !board.inBounds(b.r, b.c)){
            throw new InvalidSwapException("Position out of bounds: (" + a.r + ", " + a.c + ") or (" + b.r + ", " + b.c + ")" );
        }

        if (!board.areAdjacent(a, b)){
           throw new InvalidSwapException("Gems are not adjacent: (" + a.r + ", " + a.c + ") and (" + b.r + ", " + b.c + ")" );
        }

        GameLogger.info("Swap performed: (" +  a.r + ", " + a.c + ") < -> " + b.r + ", " + b.c + ")");
        saveState();

        board.swap(a, b);

        Set<Pos> matches = detector.findAllMatches(board);

        if(matches.isEmpty()){
            System.out.println("No mathes, swapping back");
            board.swap(a, b);
            return Result.success(false);
        }

        GameLogger.info("Found " + matches.size() + " mathes!");
        movesLeft--;
        GameLogger.info("Moves left: " + movesLeft);
        notifyGameEvent(GameEventType.MOVES_CHANGED);

        resolveCascades();


        if(isWin()){
            GameLogger.info("Game finished: WIN with score " + score);
            gameFinished = true;
            notifyGameEvent(GameEventType.GAME_FINISHED);
        } else if (isLose()){
            GameLogger.info("Game finished: LOSE with score " + score);
            gameFinished = true;
            notifyGameEvent(GameEventType.GAME_FINISHED);
        }

        return Result.success(true);
    }

    // Opakuje odstraňovanie zhôd a dopĺňanie dosky kým existujú kaskády
    private void resolveCascades() {
        boolean hasMatches;
        int cascadeLevel = 0;

        do {
            hasMatches = false;

            // 1. Najprv nájdeme bonusy (4+ v rade) – IBA z obyčajných drahokamov
            var bonusInfo = detector.findBonusPosition(board);
            if (bonusInfo != null) {
                hasMatches = true;
                Pos bonusPos = bonusInfo.getKey();
                String bonusType = bonusInfo.getValue();
                GameLogger.info("Bonus detected: " + bonusType + " at (" + bonusPos.r + "," + bonusPos.c + ")");

                Gem originalGem = board.get(bonusPos.r, bonusPos.c);
                if (originalGem != null && !(originalGem instanceof Bonus)) {
                    // Odstránime pôvodný kameň
                    board.set(bonusPos.r, bonusPos.c, null);

                    // Vytvoríme nový bonus
                    Bonus newBonus = null;
                    if (bonusType.equals("BOMB")) {
                        newBonus = new BombBonus(originalGem.getType());
                    } else if (bonusType.equals("ROW")) {
                        newBonus = new RowBonus(originalGem.getType());
                    } else if (bonusType.equals("COLUMN")) {
                        newBonus = new ColumnBonus(originalGem.getType());
                    }

                    if (newBonus != null) {
                        board.set(bonusPos.r, bonusPos.c, newBonus);
                        GameLogger.info("Bonus CREATED: " + bonusType + " at (" + bonusPos.r + "," + bonusPos.c + ")");
                    }
                }
                continue; // Po vytvorení bonusu pokračujeme ďalšou iteráciou
            }

            // 2. Potom spracujeme normálne zhody (3 v rade)
            Set<Pos> normalMatches = detector.findAllMatches(board);
            if (!normalMatches.isEmpty()) {
                hasMatches = true;
                System.out.println("Cascade level " + (++cascadeLevel) + ": removing " + normalMatches.size() + " regular matches");
                removeAndScore(normalMatches);
                applyGravity();
                refillTop();
            }

        } while (hasMatches);

        if (isWin()) {
            System.out.println("YOU WIN");
        }
        if (cascadeLevel > 0) {
            System.out.println("Total cascades: " + cascadeLevel);
        }
    }

    // Odstráni zhodné drahokamy a pripočíta body a zozbierané kusy
    private void removeAndScore(Set<Pos> matches){
        for (Pos p : matches){
            Gem g = board.get(p.r, p.c);
            if(g != null){
                GemType type = g.getType();
                int points = type.getPoints();

                int targetScore = getTargetStore();

                if(targetScore > 0){
                    if (score + points > targetScore){
                        points = targetScore - score;
                    }
                }

                int targetCount = getTargetCountForType(type);
                if(targetCount > 0){
                    int currentCount = collected.get(type);
                    if(currentCount >= targetCount){
                        board.set(p.r, p.c, null);
                        continue;
                    }

                    if (currentCount + 1 > targetCount){
                        board.set(p.r, p.c, null);
                        continue;
                    }
                }

                score += points;

                collected.put(type, collected.get(type) + 1);
                GameLogger.debug("Removed: " + type + " +" + points + "points, total score: " + score);
                notifyGameEvent(GameEventType.SCORE_CHANGED);
                notifyGameEvent(GameEventType.GEMS_COLLECTED);
            }
            board.set(p.r, p.c, null);
        }
    }

    // Vráti požadovaný počet drahokamov daného typu z cieľa
    private int getTargetCountForType(GemType type){
        Goal goal = cfg.goal;

        if(goal instanceof CollectGoal){
            return ((CollectGoal) goal).getRequired().getOrDefault(type, 0);
        }

        if (goal instanceof AllOfGoal){
            for (Goal g : ((AllOfGoal) goal).getGoals()){
                if (g instanceof CollectGoal) {
                    return ((CollectGoal) g).getRequired().getOrDefault(type, 0);
                }
            }
        }
        return -1;
    }

    // Vráti cieľové skóre z konfigurácie
    private int getTargetStore(){
        Goal goal = cfg.goal;

        if(goal instanceof ScoreGoal){
            return ((ScoreGoal) goal).getTarget();
        }

        if (goal instanceof AllOfGoal){
            for (Goal g: ((AllOfGoal) goal).getGoals()){
                if (g instanceof ScoreGoal){
                    return ((ScoreGoal) g).getTarget();
                }
            }
        }
        return -1;
    }

    // Aplikuje gravitáciu - drahokamy padajú nadol na prázdne miesta
    private void applyGravity(){
        for (int c = 0; c < board.cols(); c++){
            int writeRow = board.rows() - 1;

            for (int r = board.rows() - 1; r>= 0; r--){
                Gem g = board.get(r, c);
                if(g != null){
                    if (writeRow != r){
                        board.set(writeRow, c, g);
                        board.set(r, c, null);
                    }
                    writeRow--;
                }
            }
        }
    }

    // Doplní prázdne miesta v hornej časti dosky novými náhodnými drahokamami
    private void refillTop(){
        for (int c = 0; c < board.cols(); c++){
            for (int r = 0; r < board.rows(); r++){
                if(board.get(r, c) == null){
                    GemType ramdomType = GemType.randomOf(cfg.allowedTypes, rnd);
                    board.set(r, c, new Gem(ramdomType));
                }
            }
        }
    }
    // Aktivuje bonus (pomocná metóda)
    private void activateBonus(Pos pos, String bonusType, Gem bonusGem ){
        System.out.println("Activating bonus: " + bonusType + "at (" + pos.r + "," + pos.c + ")");

        Bonus bonus = (Bonus) bonusGem;
        bonus.activate(board, pos);
    }
// Vráti späť posledný ťah (undo)
    public boolean undo(){
        if (history.isEmpty()){
            GameLogger.debug("Undo attempted but history is empty");
            return false;
        }
        MementoGame memento = history.pop();
        restoreFromMemento(memento);
        GameLogger.info("Undo performed, restored state with " + movesLeft + " moves left");
        return true;
    }
    // Obnoví stav z mementa
    private void restoreFromMemento(MementoGame memento){
        Gem[][] savedGrid = memento.getBoardSnapshot();
        for (int r = 0; r < board.rows(); r++){
            for (int c = 0; c < board.cols(); c++){
                board.set(r, c, savedGrid[r][c]);
            }
        }
        this.score = memento.getScore();
        this.movesLeft = memento.getMovesLeft();
        this.collected.clear();
        this.collected.putAll(memento.getCollected());
    }
//Vytvorí snímok aktuálneho stavu hry (pre autosave)
    public synchronized GameSnapshot createSnapshot(){
        return new GameSnapshot(board, score, movesLeft, collected);
    }
//Obnoví stav hry zo snímku.
    public synchronized void restoreFromSnapshot(GameSnapshot snapshot){
        for (int r = 0; r < board.rows(); r++){
            for (int c = 0; c < board.cols(); c++){
                GemType type = snapshot.getBoardTypes()[r][c];
                board.set(r, c, type != null ? new Gem(type) : null);
            }
        }
        this.score = snapshot.getScore();
        this.movesLeft = snapshot.getMovesLeft();
        this.collected.clear();
        this.collected.putAll(snapshot.getCollected());
        notifyGameEvent(GameEventType.SCORE_CHANGED);
        notifyGameEvent(GameEventType.MOVES_CHANGED);
        GameLogger.info("Game restored from autosave");
    }
//Premieša dosku, ale zachová skóre, ťahy a zozbierané drahokamy
    public void shuffleBoard() {
        int currentScore = this.score;
        int currentMovesLeft = this.movesLeft;
        EnumMap<GemType, Integer> currentCollected = new EnumMap<>(collected);

        board.fillRandomNoInitialMatches(cfg.allowedTypes, rnd);

        this.score = currentScore;
        this.movesLeft = currentMovesLeft;
        this.collected.clear();
        this.collected.putAll(currentCollected);

        notifyGameEvent(GameEventType.SCORE_CHANGED);
        notifyGameEvent(GameEventType.GEMS_COLLECTED);
        notifyGameEvent(GameEventType.MOVES_CHANGED);

        GameLogger.info("Board shuffled, progress preserved");
    }
}


