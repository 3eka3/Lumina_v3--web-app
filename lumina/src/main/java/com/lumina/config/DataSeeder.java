package com.lumina.config;

import com.lumina.model.Essay;
import com.lumina.model.Question;
import com.lumina.service.EssayService;
import com.lumina.service.QuestionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.*;

/**
 * Runs once on startup and inserts essays + questions if they don't exist yet.
 * Each subject+level has 15 questions stored in the DB.
 * The quiz randomly picks 10 per attempt via ORDER BY RAND() LIMIT 10.
 *
 * To add more questions: just add entries to the qData list below and restart.
 */
@Component
public class
DataSeeder implements CommandLineRunner {

    private final EssayService    essayService;
    private final QuestionService questionService;

    public DataSeeder(EssayService essayService, QuestionService questionService) {
        this.essayService    = essayService;
        this.questionService = questionService;
    }

    @Override
    public void run(String... args) {
        seedEssays();
        seedQuestions();
        System.out.println("[Lumina] Database seeding complete.");
    }

    private void seedEssays() {
        Object[][] essays = {
            {"Math","Easy","Math - Easy: Basic Arithmetic",
             "The four basic operations are addition, subtraction, multiplication, and division. " +
             "Addition combines numbers. Subtraction finds the difference. Multiplication is repeated addition. " +
             "Division splits into equal parts. These are the foundation of all mathematics."},
            {"Math","Medium","Math - Medium: Fractions and Equations",
             "Fractions represent parts of a whole, e.g. 1/4 of a pizza. Decimals like 0.5 mean one half. " +
             "Basic equations such as 2 + x = 5 involve finding an unknown. Problem-solving uses diagrams and checking answers."},
            {"Math","Hard","Math - Hard: Algebra, Geometry and Powers",
             "Algebra uses symbols for unknowns. Geometry studies shapes and proofs. Powers like 2^6 = 64 " +
             "mean repeated multiplication. Square roots reverse powers: sqrt(64) = 8. These support science and engineering."},
            {"History","Easy","History - Easy: Ancient Civilizations",
             "Columbus reached the Americas in 1492. Ancient Egypt flourished along the Nile River. " +
             "Early civilizations developed writing, laws, and cities. The American Civil War was fought in the 1860s."},
            {"History","Medium","History - Medium: Revolutions and Empires",
             "The French Revolution began in 1789 promoting liberty. The Industrial Revolution introduced factories. " +
             "The Roman Empire united Europe under central government for centuries."},
            {"History","Hard","History - Hard: World Wars and Modern History",
             "World War I (1914-1918) was triggered by nationalism and alliances. World War II (1939-1945) saw " +
             "fascism and the Holocaust. The Cold War divided the world between the USA and USSR until 1991."},
            {"Biology","Easy","Biology - Easy: Living Things",
             "All living things share cells, growth, reproduction, and response to stimuli. Plants make food via " +
             "photosynthesis using sunlight, water, and CO2. Animals are vertebrates or invertebrates."},
            {"Biology","Medium","Biology - Medium: Cells and Genetics",
             "The cell is the basic unit of life. DNA carries genetic information in the nucleus. " +
             "Mitosis is cell division for growth; meiosis produces sex cells. Genes pass traits from parents to offspring."},
            {"Biology","Hard","Biology - Hard: Evolution and Ecosystems",
             "Darwin's natural selection explains how species adapt. Ecosystems link producers, consumers, and decomposers. " +
             "Homeostasis maintains stable internal conditions in organisms."},
            {"Geography","Easy","Geography - Easy: Continents and Capitals",
             "There are 7 continents. The largest is Asia. A capital city is the seat of government. " +
             "Maps use a compass to show direction. The Nile is the longest river."},
            {"Geography","Medium","Geography - Medium: Climate and Landforms",
             "Climate types include tropical, desert, temperate, and polar. Major landforms include mountains, " +
             "valleys, plains, and plateaus. Rivers shape both geography and human settlement."},
            {"Geography","Hard","Geography - Hard: Geopolitics and Environment",
             "Globalization connects economies worldwide. Climate change results from greenhouse gas emissions. " +
             "Geopolitical conflicts arise over resources, borders, and ideology."},
            {"English","Easy","English - Easy: Grammar Basics",
             "A sentence needs a subject and a verb. Nouns name people, places, or things. " +
             "Adjectives describe nouns. Punctuation marks like periods and question marks end sentences correctly."},
            {"English","Medium","English - Medium: Paragraphs and Comprehension",
             "A paragraph has a topic sentence, supporting sentences, and a conclusion. Conjunctions connect ideas. " +
             "Reading comprehension involves identifying the main idea, details, and author purpose."},
            {"English","Hard","English - Hard: Essay Writing and Rhetoric",
             "A thesis statement presents the essay main argument. Rhetorical devices include metaphor and alliteration. " +
             "Critical writing requires evidence, logical structure, and awareness of tone and audience."}
        };

        for (Object[] e : essays) {
            String subject = (String) e[0], level = (String) e[1];
            if (!essayService.hasEssay(subject, level)) {
                essayService.save(new Essay(subject, level, (String) e[2], (String) e[3]));
            }
        }
    }

    private void seedQuestions() {
        String[][] qData = {
            // Math Easy (15)
            {"Math","Easy","What is 2 + 2?","4"},
            {"Math","Easy","What is 5 - 3?","2"},
            {"Math","Easy","What is 7 + 1?","8"},
            {"Math","Easy","What is 9 - 4?","5"},
            {"Math","Easy","What is 6 + 3?","9"},
            {"Math","Easy","What is 8 - 2?","6"},
            {"Math","Easy","What is 4 + 5?","9"},
            {"Math","Easy","What is 10 - 6?","4"},
            {"Math","Easy","What is 3 + 3?","6"},
            {"Math","Easy","What is 7 - 1?","6"},
            {"Math","Easy","What is 1 + 9?","10"},
            {"Math","Easy","What is 12 - 5?","7"},
            {"Math","Easy","What is 4 + 4?","8"},
            {"Math","Easy","What is 15 - 8?","7"},
            {"Math","Easy","What is 6 + 7?","13"},
            // Math Medium (15)
            {"Math","Medium","What is 10 / 2?","5"},
            {"Math","Medium","What is 3 x 4?","12"},
            {"Math","Medium","What is 15 / 3?","5"},
            {"Math","Medium","What is 6 x 2?","12"},
            {"Math","Medium","What is 20 / 4?","5"},
            {"Math","Medium","What is 7 x 3?","21"},
            {"Math","Medium","What is 18 / 6?","3"},
            {"Math","Medium","What is 5 x 5?","25"},
            {"Math","Medium","What is 24 / 8?","3"},
            {"Math","Medium","What is 9 x 2?","18"},
            {"Math","Medium","What is 1/2 as a decimal?","0.5"},
            {"Math","Medium","What is 1/4 as a decimal?","0.25"},
            {"Math","Medium","What is 36 / 6?","6"},
            {"Math","Medium","What is 8 x 4?","32"},
            {"Math","Medium","Solve: x + 3 = 7. What is x?","4"},
            // Math Hard (15)
            {"Math","Hard","What is the square root of 81?","9"},
            {"Math","Hard","What is 3^2?","9"},
            {"Math","Hard","What is the square root of 64?","8"},
            {"Math","Hard","What is 2^4?","16"},
            {"Math","Hard","What is the square root of 100?","10"},
            {"Math","Hard","What is 5^2?","25"},
            {"Math","Hard","What is the square root of 49?","7"},
            {"Math","Hard","What is 4^2?","16"},
            {"Math","Hard","What is the square root of 36?","6"},
            {"Math","Hard","What is 2^5?","32"},
            {"Math","Hard","What is 7^2?","49"},
            {"Math","Hard","What is the square root of 144?","12"},
            {"Math","Hard","What is 10^3?","1000"},
            {"Math","Hard","Solve: 2x = 14. What is x?","7"},
            {"Math","Hard","What is the square root of 25?","5"},
            // History Easy (15)
            {"History","Easy","In what year did Columbus reach the Americas?","1492"},
            {"History","Easy","Along which river did Ancient Egypt grow?","nile"},
            {"History","Easy","What is a monarch?","a king or queen"},
            {"History","Easy","What decade was the American Civil War fought?","1860s"},
            {"History","Easy","What does ancient mean?","very old"},
            {"History","Easy","Name one ancient civilization.","egypt"},
            {"History","Easy","Who sailed from Spain in 1492?","columbus"},
            {"History","Easy","What did early civilizations build near rivers?","cities"},
            {"History","Easy","What is history the study of?","past events"},
            {"History","Easy","What country did Columbus sail from?","spain"},
            {"History","Easy","What did the Nile provide to Egypt?","water"},
            {"History","Easy","Name a type of ancient ruler.","king"},
            {"History","Easy","What period came before the Middle Ages?","ancient period"},
            {"History","Easy","Name one thing ancient civilizations developed.","writing"},
            {"History","Easy","What continent did Columbus reach?","americas"},
            // History Medium (15)
            {"History","Medium","When did the French Revolution begin?","1789"},
            {"History","Medium","What did the Industrial Revolution introduce?","factories"},
            {"History","Medium","What empire united much of Europe?","roman empire"},
            {"History","Medium","What value did the French Revolution promote?","liberty"},
            {"History","Medium","What replaced monarchy after the French Revolution?","republic"},
            {"History","Medium","What powered early Industrial Revolution factories?","steam"},
            {"History","Medium","What slogan came from the French Revolution?","liberty equality fraternity"},
            {"History","Medium","Name one effect of the Industrial Revolution.","urbanization"},
            {"History","Medium","What city was the capital of the Roman Empire?","rome"},
            {"History","Medium","What country had the first Industrial Revolution?","england"},
            {"History","Medium","Who was executed during the French Revolution?","king louis xvi"},
            {"History","Medium","What was a guillotine used for?","execution"},
            {"History","Medium","What fell in 476 AD?","western roman empire"},
            {"History","Medium","Who built the Colosseum?","romans"},
            {"History","Medium","What language did Romans speak?","latin"},
            // History Hard (15)
            {"History","Hard","When did World War I start?","1914"},
            {"History","Hard","When did World War II end?","1945"},
            {"History","Hard","What ideology did Nazi Germany promote?","fascism"},
            {"History","Hard","What event triggered World War I?","assassination of archduke franz ferdinand"},
            {"History","Hard","What was the Cold War?","conflict between usa and ussr"},
            {"History","Hard","What year did the Berlin Wall fall?","1989"},
            {"History","Hard","What was the Holocaust?","genocide of jewish people"},
            {"History","Hard","What treaty ended World War I?","treaty of versailles"},
            {"History","Hard","When did the Soviet Union collapse?","1991"},
            {"History","Hard","What was D-Day?","allied invasion of normandy"},
            {"History","Hard","Who led Nazi Germany?","adolf hitler"},
            {"History","Hard","What alliance opposed the Axis powers?","allies"},
            {"History","Hard","Name one cause of World War I.","nationalism"},
            {"History","Hard","What cities were atomic bombed in WWII?","hiroshima and nagasaki"},
            {"History","Hard","What was the Marshall Plan?","us aid to rebuild europe after wwii"},
            // Biology Easy (15)
            {"Biology","Easy","What process do plants use to make food?","photosynthesis"},
            {"Biology","Easy","What do all living things have?","cells"},
            {"Biology","Easy","What gas do plants absorb in photosynthesis?","carbon dioxide"},
            {"Biology","Easy","What is an invertebrate?","animal without a backbone"},
            {"Biology","Easy","What organ pumps blood?","heart"},
            {"Biology","Easy","What do lungs do?","breathe"},
            {"Biology","Easy","Name one thing living things do.","grow"},
            {"Biology","Easy","What is the basic unit of life?","cell"},
            {"Biology","Easy","What do plants produce in photosynthesis?","oxygen"},
            {"Biology","Easy","Name an invertebrate.","spider"},
            {"Biology","Easy","What kingdom do mushrooms belong to?","fungi"},
            {"Biology","Easy","Name a vertebrate.","dog"},
            {"Biology","Easy","What do plants need to grow?","sunlight"},
            {"Biology","Easy","What do animals need to survive?","food"},
            {"Biology","Easy","What is a habitat?","place where an organism lives"},
            // Biology Medium (15)
            {"Biology","Medium","What carries genetic information?","dna"},
            {"Biology","Medium","What is cell division for growth called?","mitosis"},
            {"Biology","Medium","What is the powerhouse of the cell?","mitochondria"},
            {"Biology","Medium","What type of division produces sex cells?","meiosis"},
            {"Biology","Medium","Where is DNA found?","nucleus"},
            {"Biology","Medium","What are genes?","units of heredity"},
            {"Biology","Medium","What is a chromosome?","structure carrying dna"},
            {"Biology","Medium","How many chromosomes do humans have?","46"},
            {"Biology","Medium","What does the cell membrane do?","controls what enters and exits"},
            {"Biology","Medium","What organelle makes proteins?","ribosome"},
            {"Biology","Medium","What is osmosis?","movement of water through a membrane"},
            {"Biology","Medium","What is a phenotype?","observable traits of an organism"},
            {"Biology","Medium","What is a genotype?","genetic makeup of an organism"},
            {"Biology","Medium","What is heredity?","passing traits from parents to offspring"},
            {"Biology","Medium","Name the four DNA bases.","adenine thymine guanine cytosine"},
            // Biology Hard (15)
            {"Biology","Hard","Who proposed natural selection?","darwin"},
            {"Biology","Hard","What is homeostasis?","maintaining stable internal conditions"},
            {"Biology","Hard","What is an ecosystem?","community of organisms and their environment"},
            {"Biology","Hard","What is a food web?","network of feeding relationships"},
            {"Biology","Hard","What are producers?","organisms that make their own food"},
            {"Biology","Hard","What drives natural selection?","survival of the fittest"},
            {"Biology","Hard","What is speciation?","formation of new species"},
            {"Biology","Hard","What do decomposers do?","break down dead matter"},
            {"Biology","Hard","What is a niche?","role of a species in its ecosystem"},
            {"Biology","Hard","What is biodiversity?","variety of life in an area"},
            {"Biology","Hard","What is a mutation?","change in dna sequence"},
            {"Biology","Hard","Name one type of symbiosis.","mutualism"},
            {"Biology","Hard","What is an adaptation?","trait that improves survival"},
            {"Biology","Hard","What is a trophic level?","position in a food chain"},
            {"Biology","Hard","What is the carbon cycle?","movement of carbon through ecosystems"},
            // Geography Easy (15)
            {"Geography","Easy","How many continents are there?","7"},
            {"Geography","Easy","What is the largest continent?","asia"},
            {"Geography","Easy","What is the capital of France?","paris"},
            {"Geography","Easy","What is the largest ocean?","pacific"},
            {"Geography","Easy","What is the longest river?","nile"},
            {"Geography","Easy","What country has the most people?","china"},
            {"Geography","Easy","What continent is Egypt in?","africa"},
            {"Geography","Easy","What is the capital of the USA?","washington dc"},
            {"Geography","Easy","What is the smallest continent?","australia"},
            {"Geography","Easy","What ocean borders Europe to the west?","atlantic"},
            {"Geography","Easy","What is a peninsula?","land surrounded by water on three sides"},
            {"Geography","Easy","What country is the Amazon in?","brazil"},
            {"Geography","Easy","What is a capital city?","seat of government"},
            {"Geography","Easy","Name a continent in the Southern Hemisphere.","australia"},
            {"Geography","Easy","What tool shows direction on a map?","compass"},
            // Geography Medium (15)
            {"Geography","Medium","What is the driest climate?","desert"},
            {"Geography","Medium","Name a mountain range in Europe.","alps"},
            {"Geography","Medium","What is a plateau?","flat elevated land"},
            {"Geography","Medium","What causes seasons?","earth tilt"},
            {"Geography","Medium","What is a delta?","land formed at river mouth"},
            {"Geography","Medium","What climate does the Amazon have?","tropical"},
            {"Geography","Medium","What is erosion?","wearing away of land"},
            {"Geography","Medium","Name the longest mountain range.","andes"},
            {"Geography","Medium","What is a fjord?","narrow sea inlet between cliffs"},
            {"Geography","Medium","What is latitude?","distance north or south of equator"},
            {"Geography","Medium","What is longitude?","distance east or west of prime meridian"},
            {"Geography","Medium","Name one renewable energy source.","solar"},
            {"Geography","Medium","What is urbanization?","movement of people to cities"},
            {"Geography","Medium","What is deforestation?","clearing of forests"},
            {"Geography","Medium","What is a tributary?","river that flows into another"},
            // Geography Hard (15)
            {"Geography","Hard","What is globalization?","increased global connectivity"},
            {"Geography","Hard","What gas causes the greenhouse effect?","carbon dioxide"},
            {"Geography","Hard","What is the Ring of Fire?","volcanic zone around the pacific"},
            {"Geography","Hard","What causes tectonic plates to move?","convection currents"},
            {"Geography","Hard","What is desertification?","land turning into desert"},
            {"Geography","Hard","What is acid rain caused by?","sulfur dioxide emissions"},
            {"Geography","Hard","Name one effect of climate change.","rising sea levels"},
            {"Geography","Hard","What is a trade wind?","steady wind toward the equator"},
            {"Geography","Hard","What is the Coriolis effect?","deflection of winds due to earth rotation"},
            {"Geography","Hard","Name one geopolitical organization.","united nations"},
            {"Geography","Hard","What is GDP?","gross domestic product"},
            {"Geography","Hard","What is migration?","movement of people from one place to another"},
            {"Geography","Hard","What is a carbon footprint?","total greenhouse gas emissions by a person"},
            {"Geography","Hard","What is geopolitics?","study of politics and geography"},
            {"Geography","Hard","What is the human development index?","measure of country development"},
            // English Easy (15)
            {"English","Easy","What is a noun?","a person place or thing"},
            {"English","Easy","What is a verb?","an action word"},
            {"English","Easy","What punctuation ends a sentence?","period"},
            {"English","Easy","What is an adjective?","a word that describes a noun"},
            {"English","Easy","What is a pronoun?","a word replacing a noun"},
            {"English","Easy","Name a pronoun.","he"},
            {"English","Easy","What tense describes current action?","present"},
            {"English","Easy","What is the opposite of hot?","cold"},
            {"English","Easy","What punctuation ends a question?","question mark"},
            {"English","Easy","What is an adverb?","a word that describes a verb"},
            {"English","Easy","Name a conjunction.","and"},
            {"English","Easy","What is a sentence?","group of words expressing a complete thought"},
            {"English","Easy","What is a synonym for big?","large"},
            {"English","Easy","What does a capital letter start?","a sentence"},
            {"English","Easy","What is a greeting?","hello"},
            // English Medium (15)
            {"English","Medium","What is a topic sentence?","sentence stating the main idea"},
            {"English","Medium","What connects two clauses?","conjunction"},
            {"English","Medium","What is a synonym for happy?","glad"},
            {"English","Medium","What tense is used for routines?","present simple"},
            {"English","Medium","What is a paragraph?","group of sentences about one idea"},
            {"English","Medium","What shows possession?","apostrophe"},
            {"English","Medium","What is an idiom?","phrase with figurative meaning"},
            {"English","Medium","What does infer mean?","deduce from evidence"},
            {"English","Medium","What is a simile?","comparison using like or as"},
            {"English","Medium","What is a metaphor?","direct comparison without like or as"},
            {"English","Medium","What is active voice?","subject performs the action"},
            {"English","Medium","Name one type of figurative language.","simile"},
            {"English","Medium","What is reading comprehension?","understanding written text"},
            {"English","Medium","What is a concluding sentence?","sentence that summarizes a paragraph"},
            {"English","Medium","What is a compound sentence?","two independent clauses joined by a conjunction"},
            // English Hard (15)
            {"English","Hard","What is a thesis statement?","sentence stating the essay main argument"},
            {"English","Hard","What is tone in writing?","writer attitude toward the subject"},
            {"English","Hard","Name one rhetorical device.","metaphor"},
            {"English","Hard","What is cohesion in a text?","flow and connectedness of ideas"},
            {"English","Hard","What is an argumentative essay?","essay that defends a position"},
            {"English","Hard","What is citation used for?","to show source of information"},
            {"English","Hard","What is an oxymoron?","two opposite words combined"},
            {"English","Hard","What does paraphrase mean?","restate in your own words"},
            {"English","Hard","What is academic register?","formal style of writing"},
            {"English","Hard","What is alliteration?","repetition of initial consonant sounds"},
            {"English","Hard","What is a counterargument?","opposing viewpoint in an essay"},
            {"English","Hard","What is diction?","word choice in writing"},
            {"English","Hard","What is a logical fallacy?","error in reasoning"},
            {"English","Hard","What is personification?","giving human traits to non-human things"},
            {"English","Hard","What is anaphora?","repetition of words at start of sentences"}
        };

        // Only seed a subject+level if no questions exist for it yet
        Set<String> seeded = new HashSet<>();
        for (String[] q : qData) {
            String key = q[0] + "|" + q[1];
            if (!seeded.contains(key) && questionService.hasQuestions(q[0], q[1])) {
                seeded.add(key);
            }
        }
        for (String[] q : qData) {
            String key = q[0] + "|" + q[1];
            if (!seeded.contains(key)) {
                questionService.save(new Question(q[0], q[1], q[2], q[3]));
            }
        }
    }
}
