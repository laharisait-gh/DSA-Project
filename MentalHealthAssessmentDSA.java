import java.util.*;

/**
 * Mental Health Self-Assessment System — DSA Edition
 *
 * DSA Concepts Used:
 *  1. Singly Linked List    -> stores assessment questions as nodes
 *  2. Queue (LinkedList)    -> delivers questions in FIFO order
 *  3. Stack (ArrayDeque)    -> tracks answer history for undo (LIFO)
 *  4. HashMap (Hashing)     -> stores topic -> answer mappings
 *  5. Bubble Sort           -> sorts responses by severity (high to low)
 *  6. Binary Search         -> finds result level from sorted score table
 *  7. Priority Queue (Heap) -> ranks top 3 concerns by severity
 */
public class MentalHealthAssessmentDSA {

    // ANSI Color Codes
    static final String RESET  = "\033[0m";
    static final String BOLD   = "\033[1m";
    static final String CYAN   = "\033[36m";
    static final String GREEN  = "\033[32m";
    static final String YELLOW = "\033[33m";
    static final String RED    = "\033[31m";
    static final String BLUE   = "\033[34m";
    static final String PURPLE = "\033[35m";

    // Score table used for Binary Search
    static final int[]    SCORE_THRESHOLDS = {0, 5, 10, 15, 20};
    static final String[] SCORE_LEVELS     = {"Minimal / None", "Mild", "Moderate", "Moderately Severe", "Severe"};
    static final String[] SCORE_COLORS     = {"\033[32m", "\033[33m", "\033[33m", "\033[31m", "\033[31m"};

    // =========================================================================
    // DSA #1: SINGLY LINKED LIST NODE
    // =========================================================================
    static class QuestionNode {
        int id;
        String topic;
        String question;
        QuestionNode next;

        QuestionNode(int id, String topic, String question) {
            this.id = id;
            this.topic = topic;
            this.question = question;
            this.next = null;
        }
    }

    // =========================================================================
    // DSA #1: SINGLY LINKED LIST
    // =========================================================================
    static class QuestionLinkedList {
        QuestionNode head;
        int size;

        void add(int id, String topic, String question) {
            QuestionNode node = new QuestionNode(id, topic, question);
            if (head == null) {
                head = node;
            } else {
                QuestionNode curr = head;
                while (curr.next != null) curr = curr.next;
                curr.next = node;
            }
            size++;
        }

        QuestionNode findById(int id) {
            QuestionNode curr = head;
            while (curr != null) {
                if (curr.id == id) return curr;
                curr = curr.next;
            }
            return null;
        }

        // Convert linked list into a LinkedList-based queue
        LinkedList<QuestionNode> toLinkedListQueue() {
            LinkedList<QuestionNode> q = new LinkedList<>();
            QuestionNode curr = head;
            while (curr != null) {
                q.add(curr);
                curr = curr.next;
            }
            return q;
        }
    }

    // =========================================================================
    // DSA #3: STACK using ArrayDeque
    // =========================================================================
    static class AnswerStack {
        private final ArrayDeque<int[]> stack = new ArrayDeque<>();

        void push(int questionId, int answer) {
            stack.push(new int[]{questionId, answer});
        }

        int[] pop() {
            return stack.isEmpty() ? null : stack.pop();
        }

        boolean isEmpty() { return stack.isEmpty(); }
        int size()        { return stack.size(); }
    }

    // =========================================================================
    // Response entry — used in Bubble Sort and Priority Queue
    // =========================================================================
    static class ResponseEntry {
        String topic;
        int score;

        ResponseEntry(String topic, int score) {
            this.topic = topic;
            this.score = score;
        }
    }

    // =========================================================================
    // MAIN
    // =========================================================================
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printBanner();

        System.out.print(BOLD + "  Enter your name: " + RESET);
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "User";

        System.out.println("\n" + CYAN + "  Hello, " + name + "! Let's begin your mental health check-in." + RESET);
        System.out.println("  Answer each question: 0 = Not at all, 3 = Nearly every day.");
        System.out.println("  " + YELLOW + "Tip: type 'u' at any point to undo your last answer." + RESET);
        System.out.println("  " + RED + "Note: This is NOT a clinical diagnosis. Consult a professional." + RESET);
        pressEnterToContinue(scanner);

        // DSA #1: Build questions using Singly Linked List
        QuestionLinkedList questionList = buildQuestions();

        // DSA #2: Load questions into a Queue (LinkedList)
        LinkedList<QuestionNode> queue = questionList.toLinkedListQueue();

        // DSA #4: HashMap to store topic -> score
        LinkedHashMap<String, Integer> answerMap = new LinkedHashMap<>();

        // DSA #3: Stack for undo support
        AnswerStack history = new AnswerStack();

        // Collect answers
        collectAnswers(scanner, queue, questionList, answerMap, history);

        // Safety check for self-harm
        int selfHarmScore = answerMap.getOrDefault("Self-Harm Thoughts", 0);
        if (selfHarmScore >= 1) {
            System.out.println("\n" + RED + BOLD
                + "  !! You indicated thoughts of self-harm. Please reach out to a mental\n"
                + "     health professional or crisis helpline immediately. You are not alone."
                + RESET);
        }

        // Build ResponseEntry array from HashMap
        ResponseEntry[] responses = new ResponseEntry[answerMap.size()];
        int idx = 0, totalScore = 0;
        for (Map.Entry<String, Integer> e : answerMap.entrySet()) {
            responses[idx++] = new ResponseEntry(e.getKey(), e.getValue());
            totalScore += e.getValue();
        }

        // DSA #5: Bubble Sort — sort by score descending
        bubbleSortDescending(responses);

        // DSA #6: Binary Search — find result level
        int levelIdx = binarySearchLevel(totalScore);
        String level = SCORE_LEVELS[levelIdx];
        String levelColor = SCORE_COLORS[levelIdx];

        // DSA #7: Priority Queue (Max Heap) — top concerns
        PriorityQueue<ResponseEntry> maxHeap =
            new PriorityQueue<>((a, b) -> b.score - a.score);
        for (ResponseEntry r : responses) maxHeap.add(r);

        // Print results
        printResults(totalScore, level, levelColor);
        printTopConcerns(maxHeap);
        printSortedSummary(responses);
        printRecommendations(totalScore);
        printDSAFooter();

        System.out.println("\n" + CYAN + "  Thank you, " + name + ". Take care of yourself!" + RESET);
        System.out.println("  " + "=".repeat(60) + "\n");
        scanner.close();
    }

    // =========================================================================
    // BUILD QUESTIONS — populates the Singly Linked List
    // =========================================================================
    static QuestionLinkedList buildQuestions() {
        QuestionLinkedList list = new QuestionLinkedList();
        list.add(1,  "Interest / Pleasure",    "How often have you felt little interest or pleasure in doing things?");
        list.add(2,  "Feeling Down / Hopeless", "How often have you felt down, depressed, or hopeless?");
        list.add(3,  "Sleep Issues",            "How often have you had trouble sleeping or slept too much?");
        list.add(4,  "Energy Levels",           "How often have you felt tired or had little energy?");
        list.add(5,  "Anxiety / Nervousness",   "How often have you felt nervous, anxious, or on edge?");
        list.add(6,  "Uncontrollable Worry",    "How often have you been unable to stop or control worrying?");
        list.add(7,  "Restlessness",            "How often have you felt so restless it was hard to sit still?");
        list.add(8,  "Concentration",           "How often have you had difficulty concentrating?");
        list.add(9,  "Self-Worth",              "How often have you felt bad about yourself or like a failure?");
        list.add(10, "Self-Harm Thoughts",      "How often have you had thoughts of self-harm or being better off dead?");
        return list;
    }

    // =========================================================================
    // COLLECT ANSWERS — Queue (ask) + Stack (undo) + HashMap (store)
    // =========================================================================
    static void collectAnswers(Scanner scanner,
                               LinkedList<QuestionNode> queue,
                               QuestionLinkedList allQuestions,
                               LinkedHashMap<String, Integer> answerMap,
                               AnswerStack history) {
        int total = allQuestions.size;

        while (!queue.isEmpty()) {
            QuestionNode current = queue.peek();

            System.out.println(BOLD + BLUE
                + "\n  [Queue] Question " + current.id + " of " + total + RESET);
            System.out.println("  " + current.question);
            System.out.println();
            System.out.println("    0 - Not at all");
            System.out.println("    1 - Several days");
            System.out.println("    2 - More than half the days");
            System.out.println("    3 - Nearly every day");
            System.out.print(BOLD + "\n  Answer (0-3) or 'u' to undo: " + RESET);

            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("u")) {
                if (history.isEmpty()) {
                    System.out.println(YELLOW + "  Nothing to undo!" + RESET);
                } else {
                    int[] last = history.pop();
                    QuestionNode undoNode = allQuestions.findById(last[0]);
                    if (undoNode != null) {
                        answerMap.remove(undoNode.topic);
                        queue.addFirst(undoNode); // re-insert at front of queue
                        System.out.println(GREEN + "  Undo successful! Re-answering Q"
                            + last[0] + ". [Stack depth: " + history.size() + "]" + RESET);
                    }
                }
                continue;
            }

            try {
                int choice = Integer.parseInt(input);
                if (choice < 0 || choice > 3) {
                    System.out.println(RED + "  Please enter 0, 1, 2, or 3." + RESET);
                    continue;
                }
                queue.poll();                          // DSA #2: dequeue
                history.push(current.id, choice);     // DSA #3: push to stack
                answerMap.put(current.topic, choice); // DSA #4: store in HashMap
                System.out.println(GREEN + "  Recorded! [Stack depth: " + history.size() + "]" + RESET);

            } catch (NumberFormatException e) {
                System.out.println(RED + "  Invalid input. Enter 0, 1, 2, or 3 (or 'u' to undo)." + RESET);
            }
        }
    }

    // =========================================================================
    // DSA #5: BUBBLE SORT — descending by score
    // =========================================================================
    static void bubbleSortDescending(ResponseEntry[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j].score < arr[j + 1].score) {
                    ResponseEntry tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                }
            }
        }
    }

    // =========================================================================
    // DSA #6: BINARY SEARCH — find level index from score thresholds
    // =========================================================================
    static int binarySearchLevel(int score) {
        int lo = 0, hi = SCORE_THRESHOLDS.length - 1, result = 0;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (SCORE_THRESHOLDS[mid] <= score) {
                result = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return Math.min(result, SCORE_LEVELS.length - 1);
    }

    // =========================================================================
    // PRINT HELPERS
    // =========================================================================
    static void printResults(int score, String level, String levelColor) {
        System.out.println("\n  " + "=".repeat(60));
        System.out.println(BOLD + CYAN + "              YOUR ASSESSMENT RESULTS" + RESET);
        System.out.println("  " + "=".repeat(60));
        System.out.printf("  %-32s %s%d / 30%s%n", "Total Score:", BOLD, score, RESET);
        System.out.printf("  %-32s %s%s%s%n", "Distress Level:", levelColor + BOLD, level, RESET);
        System.out.println("  " + "=".repeat(60));
    }

    static void printTopConcerns(PriorityQueue<ResponseEntry> maxHeap) {
        System.out.println("\n" + BOLD + PURPLE + "  [Priority Queue / Heap] YOUR TOP CONCERNS:" + RESET);
        System.out.println("  " + "-".repeat(60));
        int rank = 1;
        while (!maxHeap.isEmpty() && rank <= 3) {
            ResponseEntry e = maxHeap.poll();
            if (e.score == 0) break;
            System.out.printf("  #%d  %-35s Score: %s%d%s  %s%n",
                rank++, e.topic, BOLD, e.score, RESET, scoreBar(e.score));
        }
        if (rank == 1) System.out.println("  " + GREEN + "  No significant concerns detected!" + RESET);
        System.out.println("  " + "-".repeat(60));
    }

    static void printSortedSummary(ResponseEntry[] sorted) {
        System.out.println("\n" + BOLD + BLUE + "  [Bubble Sort] ALL RESPONSES — High to Low:" + RESET);
        System.out.println("  " + "-".repeat(60));
        System.out.printf("  %-4s %-35s %s%n", "Rank", "Topic", "Score");
        System.out.println("  " + "-".repeat(60));
        for (int i = 0; i < sorted.length; i++) {
            System.out.printf("  %-4d %-35s %s%d%s  %s%n",
                (i + 1), sorted[i].topic, BOLD, sorted[i].score, RESET, scoreBar(sorted[i].score));
        }
        System.out.println("  " + "-".repeat(60));
    }

    static void printRecommendations(int score) {
        System.out.println("\n" + BOLD + "  RECOMMENDATIONS:" + RESET);
        if (score <= 4) {
            System.out.println("  [OK]  Maintain a regular sleep schedule.");
            System.out.println("  [OK]  Stay physically active and socially connected.");
            System.out.println("  [OK]  Practice mindfulness or journaling.");
        } else if (score <= 9) {
            System.out.println("  [!]   Monitor your mood over the coming weeks.");
            System.out.println("  [!]   Try relaxation techniques like deep breathing.");
            System.out.println("  [!]   Talk to a trusted friend or family member.");
        } else if (score <= 14) {
            System.out.println("  [!!]  Consider scheduling an appointment with a counselor.");
            System.out.println("  [!!]  Reduce stressors where possible.");
            System.out.println("  [!!]  Avoid alcohol and maintain a regular routine.");
        } else {
            System.out.println("  [!!!] Seek support from a licensed mental health professional.");
            System.out.println("  [!!!] Reach out to a crisis helpline if you feel unsafe.");
            System.out.println("  [!!!] Let someone you trust know how you are feeling.");
        }
    }

    static void printDSAFooter() {
        System.out.println("\n" + BOLD + PURPLE + "  DSA CONCEPTS USED IN THIS PROGRAM:" + RESET);
        System.out.println("  " + "-".repeat(60));
        System.out.println("  1. Singly Linked List    -> Stored 10 questions as chained nodes");
        System.out.println("  2. Queue (LinkedList)    -> Delivered questions in FIFO order");
        System.out.println("  3. Stack (ArrayDeque)    -> Powered the undo feature (LIFO)");
        System.out.println("  4. HashMap               -> Stored topic-to-answer key-value pairs");
        System.out.println("  5. Bubble Sort           -> Sorted responses from high to low score");
        System.out.println("  6. Binary Search         -> Found result level from score thresholds");
        System.out.println("  7. Priority Queue (Heap) -> Ranked top 3 concerns by severity");
        System.out.println("  " + "-".repeat(60));
    }

    static String scoreBar(int score) {
        String c = score == 0 ? GREEN : score <= 2 ? YELLOW : RED;
        return c + "=".repeat(score) + ".".repeat(3 - score) + RESET;
    }

    static void printBanner() {
        System.out.println("\n" + CYAN + BOLD);
        System.out.println("  +============================================================+");
        System.out.println("  |   MENTAL HEALTH SELF-ASSESSMENT  --  DSA Edition          |");
        System.out.println("  |        Accessible  |  Simple  |  User-Friendly             |");
        System.out.println("  +============================================================+");
        System.out.println(RESET);
    }

    static void pressEnterToContinue(Scanner scanner) {
        System.out.print("\n  Press [ENTER] to begin...");
        scanner.nextLine();
    }
}