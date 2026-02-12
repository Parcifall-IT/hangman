package academy;

import academy.data.Dictionary;
import academy.data.DictionaryLoader;
import academy.engine.HangmanGame;
import academy.engine.InteractiveMode;
import academy.engine.NonInteractiveMode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Random;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import static java.util.Objects.nonNull;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);
    private static final ObjectReader YAML_READER =
        new ObjectMapper(new YAMLFactory()).findAndRegisterModules().reader();
    private static final Predicate<String[]> IS_TESTING_MODE = words -> nonNull(words) && words.length == 2;

    @Option(
        names = {"-s", "--font-size"},
        description = "Font size")
    int fontSize;

    @Parameters(
        paramLabel = "<word>",
        description = "Words pair for testing mode")
    private String[] words;

    @Option(
        names = {"-c", "--config"},
        description = "Path to YAML config file")
    private File configPath;

    @Option(
        names = {"-C", "--category"},
        description = "Category for the word"
    )
    private String cliCategory;

    @Option(
        names = {"-D", "--difficulty"},
        description = "Difficulty: EASY, MEDIUM or HARD"
    )
    private String cliDifficulty;

    @Option(
        names = {"--dict", "--dict-path"},
        description = "Path to words CSV (classpath or filesystem)"
    )
    private String cliDictPath;

    @Option(
        names = {"--dict-seed"},
        description = "Optional seed for Random (numeric)"
    )
    private Long cliDictSeed;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        AppConfig config = loadConfig();
        LOGGER.atInfo().addKeyValue("config", config).log("Config content");

        String categoryFromConfig = config.category();
        String difficultyFromConfig = config.difficulty();
        String dictPathFromConfig = config.dictPath();
        Long seedFromConfig = config.dictRandomSeed();

        String effectiveCategory = (cliCategory != null && !cliCategory.isBlank()) ? cliCategory : categoryFromConfig;
        String effectiveDifficulty = (cliDifficulty != null && !cliDifficulty.isBlank()) ? cliDifficulty : difficultyFromConfig;

        String effectiveDictPath = (cliDictPath != null && !cliDictPath.isBlank()) ? cliDictPath : dictPathFromConfig;
        if (effectiveDictPath == null || effectiveDictPath.isBlank()) {
            effectiveDictPath = "/words.csv";
        }
        Long effectiveSeed = (cliDictSeed != null) ? cliDictSeed : seedFromConfig;
        Random random = (effectiveSeed != null) ? new Random(effectiveSeed) : new Random();

        LOGGER.atInfo().addKeyValue("cliCategory", effectiveCategory)
            .addKeyValue("cliDifficulty", effectiveDifficulty)
            .addKeyValue("dictPath", effectiveDictPath)
            .addKeyValue("dictSeed", effectiveSeed)
            .log("Effective selection");


        HangmanGame game = new HangmanGame();

        if (IS_TESTING_MODE.test(config.words())) {
            LOGGER.atInfo().log("Non-interactive testing mode enabled");

            NonInteractiveMode nonInteractiveMode = new NonInteractiveMode(game);
            String output = nonInteractiveMode.execute(config.words()[0], config.words()[1]);
            System.out.println(output);
            return;
        }

        LOGGER.atInfo().log("Interactive mode enabled");

        Dictionary dict;
        try {
            dict = DictionaryLoader.load(effectiveDictPath, random);
            LOGGER.atInfo().addKeyValue("dictSize", dict.size()).log("Loaded dictionary");
        } catch (IOException e) {
            LOGGER.atError().log("Failed to load dictionary from {}", effectiveDictPath);
            System.err.println("Failed to load dictionary from " + effectiveDictPath + ": " + e.getMessage());
            return;
        }

        InteractiveMode interactiveMode = new InteractiveMode(game, dict, effectiveCategory, effectiveDifficulty);
        interactiveMode.start();
    }

    private AppConfig loadConfig() {
        if (configPath == null) return new AppConfig(fontSize, words, null, null, null, null);

        try {
            return YAML_READER.readValue(configPath, AppConfig.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
