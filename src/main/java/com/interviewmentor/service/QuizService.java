package com.interviewmentor.service;

import com.interviewmentor.model.Category;
import com.interviewmentor.model.Question;
import com.interviewmentor.model.QuestionResponse;
import com.interviewmentor.model.QuizAttempt;
import com.interviewmentor.repository.CategoryRepository;
import com.interviewmentor.repository.QuestionRepository;
import com.interviewmentor.repository.ResultRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service orchestrating quiz business logic, attempt submissions, and performance calculations.
 */
public class QuizService {

    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;

    public QuizService() {
        this.categoryRepository = new CategoryRepository();
        this.questionRepository = new QuestionRepository();
        this.resultRepository = new ResultRepository();
    }

    public QuizService(CategoryRepository categoryRepository,
                       QuestionRepository questionRepository,
                       ResultRepository resultRepository) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
    }

    /**
     * Retrieves all categories.
     */
    public List<Category> getAllCategories() throws SQLException {
        return categoryRepository.getAllCategories();
    }

    /**
     * Retrieves questions for a specific category.
     */
    public List<Question> getQuestionsForCategory(int categoryId) throws SQLException {
        return questionRepository.getQuestionsByCategoryId(categoryId);
    }

    /**
     * Retrieves all previous quiz attempts.
     */
    public List<QuizAttempt> getQuizHistory() throws SQLException {
        return resultRepository.getQuizAttempts();
    }

    /**
     * Submits a quiz attempt, computes accuracy, and persists the attempt and individual responses.
     *
     * @param categoryId      ID of category
     * @param startedAt       time quiz started
     * @param completedAt     time quiz completed
     * @param durationSeconds total duration in seconds
     * @param questions       questions presented
     * @param userAnswers     map of questionId -> selectedOption ("A","B","C","D" or null)
     * @param questionTimes   map of questionId -> responseTimeSeconds
     * @return persisted QuizAttempt with generated ID and computed score
     * @throws SQLException on database error
     */
    public QuizAttempt submitQuiz(int categoryId, LocalDateTime startedAt, LocalDateTime completedAt,
                                  int durationSeconds, List<Question> questions,
                                  Map<Integer, String> userAnswers,
                                  Map<Integer, Integer> questionTimes) throws SQLException {
        int totalQuestions = questions.size();
        int correctAnswers = 0;

        List<QuestionResponse> responses = new ArrayList<>();

        for (Question question : questions) {
            String selectedOption = userAnswers.get(question.getId());
            boolean isCorrect = selectedOption != null &&
                    selectedOption.trim().equalsIgnoreCase(question.getCorrectOption().trim());

            if (isCorrect) {
                correctAnswers++;
            }

            int responseTime = questionTimes != null ? questionTimes.getOrDefault(question.getId(), 0) : 0;
            QuestionResponse resp = new QuestionResponse(
                    0, // will be set once attempt is inserted
                    question.getId(),
                    selectedOption,
                    isCorrect,
                    responseTime
            );
            responses.add(resp);
        }

        double accuracy = totalQuestions > 0 ? ((double) correctAnswers / totalQuestions) * 100.0 : 0.0;
        // round to 2 decimals
        accuracy = Math.round(accuracy * 100.0) / 100.0;

        QuizAttempt attempt = new QuizAttempt(
                categoryId,
                startedAt,
                completedAt,
                totalQuestions,
                correctAnswers,
                accuracy,
                durationSeconds
        );

        // 1. Insert attempt
        int attemptId = resultRepository.insertQuizAttempt(attempt);

        // 2. Insert individual responses
        for (QuestionResponse resp : responses) {
            resp.setAttemptId(attemptId);
            resultRepository.insertQuestionResponse(resp);
        }

        return attempt;
    }

    /**
     * Computes performance metrics from historical quiz attempts.
     * Handles empty tables gracefully by returning zeroed metrics.
     */
    public PerformanceSummary getPerformanceSummary() throws SQLException {
        PerformanceSummary summary = new PerformanceSummary();
        List<QuizAttempt> attempts = resultRepository.getQuizAttempts();

        if (attempts == null || attempts.isEmpty()) {
            return summary;
        }

        int totalAttempts = attempts.size();
        int totalQuestions = 0;
        int totalCorrect = 0;
        int totalDuration = 0;

        for (QuizAttempt attempt : attempts) {
            totalQuestions += attempt.getTotalQuestions();
            totalCorrect += attempt.getCorrectAnswers();
            if (attempt.getDurationSeconds() != null) {
                totalDuration += attempt.getDurationSeconds();
            }

            String catName = attempt.getCategoryName();
            if (catName == null || catName.isEmpty()) {
                catName = "Category #" + attempt.getCategoryId();
            }

            PerformanceSummary.CategoryPerformance catPerf = summary.getCategoryBreakdown()
                    .computeIfAbsent(catName, PerformanceSummary.CategoryPerformance::new);
            catPerf.addAttempt(attempt.getTotalQuestions(), attempt.getCorrectAnswers());
        }

        summary.setTotalAttempts(totalAttempts);
        summary.setTotalQuestionsAnswered(totalQuestions);
        summary.setTotalCorrectAnswers(totalCorrect);

        double overallAccuracy = (totalQuestions > 0) ? ((double) totalCorrect / totalQuestions) * 100.0 : 0.0;
        summary.setOverallAccuracy(Math.round(overallAccuracy * 100.0) / 100.0);

        int avgDuration = (totalAttempts > 0) ? (totalDuration / totalAttempts) : 0;
        summary.setAverageDurationSeconds(avgDuration);

        // Determine weak and strong areas
        for (PerformanceSummary.CategoryPerformance cp : summary.getCategoryBreakdown().values()) {
            if (cp.getAccuracy() < 60.0) {
                summary.getWeakAreas().add(cp.getCategoryName() + " (" + String.format("%.1f", cp.getAccuracy()) + "%)");
            } else if (cp.getAccuracy() >= 75.0) {
                summary.getStrongAreas().add(cp.getCategoryName() + " (" + String.format("%.1f", cp.getAccuracy()) + "%)");
            }
        }

        return summary;
    }

    /**
     * Seeds sample interview categories (Java, DSA, DBMS, Operating Systems) and questions.
     * Idempotent: safe to run repeatedly without creating duplicate categories or questions.
     * Updates modified questions in-place while preserving primary keys and relational integrity.
     */
    public void seedDefaultCategoriesAndQuestions() throws SQLException {
        String[] defaultCategories = {"Java", "DSA", "DBMS", "Operating Systems"};

        for (String catName : defaultCategories) {
            Category existing = categoryRepository.getCategoryByName(catName);
            int catId;
            if (existing == null) {
                Category newCat = new Category(catName);
                catId = categoryRepository.insertCategory(newCat);
            } else {
                catId = existing.getId();
            }

            List<Question> existingQuestions = questionRepository.getQuestionsByCategoryId(catId);
            List<Question> targetQuestions = getSampleQuestionsFor(catName, catId);

            for (Question targetQ : targetQuestions) {
                boolean found = false;
                for (Question existingQ : existingQuestions) {
                    // 1. Direct exact match by question text
                    if (existingQ.getQuestionText().equalsIgnoreCase(targetQ.getQuestionText())) {
                        found = true;
                        if (!existingQ.getExplanation().equals(targetQ.getExplanation()) ||
                            !existingQ.getDifficulty().equals(targetQ.getDifficulty()) ||
                            !existingQ.getCorrectOption().equals(targetQ.getCorrectOption())) {
                            existingQ.setExplanation(targetQ.getExplanation());
                            existingQ.setDifficulty(targetQ.getDifficulty());
                            existingQ.setCorrectOption(targetQ.getCorrectOption());
                            questionRepository.updateQuestion(existingQ);
                        }
                        break;
                    }

                    // 2. DSA Min-Heap question phrasing correction
                    if ("DSA".equals(catName) &&
                        existingQ.getQuestionText().contains("Min-Heap of size N") &&
                        targetQ.getQuestionText().contains("Min-Heap of size N")) {
                        found = true;
                        if (!existingQ.getQuestionText().equals(targetQ.getQuestionText()) ||
                            !existingQ.getDifficulty().equals(targetQ.getDifficulty()) ||
                            !existingQ.getExplanation().equals(targetQ.getExplanation())) {
                            existingQ.setQuestionText(targetQ.getQuestionText());
                            existingQ.setExplanation(targetQ.getExplanation());
                            existingQ.setDifficulty(targetQ.getDifficulty());
                            existingQ.setOptionA(targetQ.getOptionA());
                            existingQ.setOptionB(targetQ.getOptionB());
                            existingQ.setOptionC(targetQ.getOptionC());
                            existingQ.setOptionD(targetQ.getOptionD());
                            existingQ.setCorrectOption(targetQ.getCorrectOption());
                            questionRepository.updateQuestion(existingQ);
                        }
                        break;
                    }

                    // 3. DBMS Question 13 FULL OUTER JOIN standard SQL clarification
                    if ("DBMS".equals(catName) &&
                        existingQ.getQuestionText().contains("when there is a match in either") &&
                        targetQ.getQuestionText().contains("when there is a match in either")) {
                        found = true;
                        if (!existingQ.getQuestionText().equals(targetQ.getQuestionText()) ||
                            !existingQ.getExplanation().equals(targetQ.getExplanation())) {
                            existingQ.setQuestionText(targetQ.getQuestionText());
                            existingQ.setExplanation(targetQ.getExplanation());
                            existingQ.setDifficulty(targetQ.getDifficulty());
                            existingQ.setOptionA(targetQ.getOptionA());
                            existingQ.setOptionB(targetQ.getOptionB());
                            existingQ.setOptionC(targetQ.getOptionC());
                            existingQ.setOptionD(targetQ.getOptionD());
                            existingQ.setCorrectOption(targetQ.getCorrectOption());
                            questionRepository.updateQuestion(existingQ);
                        }
                        break;
                    }
                }

                if (!found) {
                    questionRepository.insertQuestion(targetQ);
                }
            }
        }
    }

    private List<Question> getSampleQuestionsFor(String categoryName, int categoryId) {
        List<Question> list = new ArrayList<>();
        switch (categoryName) {
            case "Java":
                list.add(new Question(categoryId,
                        "What is the difference between String, StringBuilder, and StringBuffer in Java?",
                        "String is mutable; StringBuilder and StringBuffer are immutable",
                        "String is immutable; StringBuffer is thread-safe; StringBuilder is not thread-safe",
                        "StringBuilder is thread-safe; StringBuffer is non-synchronized",
                        "All three are completely mutable and thread-safe",
                        "B",
                        "String objects are immutable in Java. StringBuffer is synchronized and thread-safe, whereas StringBuilder is unsynchronized and faster for single-threaded usage.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "Which memory area in JVM is shared among all threads?",
                        "JVM Stack",
                        "Program Counter (PC) Register",
                        "Native Method Stack",
                        "Heap and Method Area",
                        "D",
                        "The Heap Area and Method Area (Metaspace in Java 8+) are shared among all threads in a JVM, while Java Stacks, PC Registers, and Native Method Stacks are thread-private.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "What happens when the 'finally' block contains a 'return' statement in a try-catch-finally block?",
                        "The try or catch return value is preserved and finally return is ignored",
                        "Compilation error occurs immediately",
                        "The return in the finally block overrides the return value of try/catch",
                        "A RuntimeException is thrown",
                        "C",
                        "If a finally block contains a return statement, it overrides any unhandled exceptions or return statements in the preceding try or catch blocks.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Which collection class maintains insertion order and allows null elements in Java?",
                        "HashSet",
                        "TreeSet",
                        "LinkedHashSet",
                        "PriorityQueue",
                        "C",
                        "LinkedHashSet maintains a doubly-linked list running through all its entries, preserving insertion order, and allows null elements.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "How does Java Garbage Collection detect objects that are no longer needed?",
                        "Reference counting only",
                        "Root Reachability Analysis (Tracing GC)",
                        "Random heap sampling",
                        "Explicit programmer deallocation triggers",
                        "B",
                        "Java uses Root Reachability (GC Roots like active thread stacks, static references) tracing to determine live objects, avoiding the cyclic reference flaws of reference counting.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "What guarantee does the 'volatile' keyword provide in Java multi-threading?",
                        "It guarantees atomic execution for compound operations like count++",
                        "It guarantees memory visibility of variable reads/writes across threads and prevents instruction reordering",
                        "It acquires an intrinsic reentrant lock on the variable's monitor",
                        "It makes the variable immutable and thread-safe",
                        "B",
                        "The volatile keyword guarantees that any read of a volatile field will see the most recent write by any thread (visibility via happens-before relationship) and prevents compiler/CPU instruction reordering. It does NOT guarantee compound atomicity (like increment operations).",
                        "Medium"));

                list.add(new Question(categoryId,
                        "If two Java objects are equal according to their equals(Object) method, what must be true about their hashCode() values?",
                        "Their hash codes must be equal",
                        "Their hash codes must be distinct",
                        "Their hash codes may or may not be equal",
                        "An IllegalStateException is thrown if hash codes match",
                        "A",
                        "According to the general contract of Object.hashCode(), if two objects are equal according to the equals(Object) method, calling hashCode() on each of the two objects must produce the same integer result. The reverse is not required.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Which of the following exceptions is a CHECKED exception in Java?",
                        "NullPointerException",
                        "IllegalArgumentException",
                        "IOException",
                        "ArrayIndexOutOfBoundsException",
                        "C",
                        "IOException directly extends java.lang.Exception (and not RuntimeException), making it a checked exception that must be either caught or declared in the throws clause. The others extend RuntimeException and are unchecked.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "Which method in the Java Stream API is an intermediate operation that maintains state?",
                        "filter()",
                        "map()",
                        "distinct()",
                        "forEach()",
                        "C",
                        "distinct() and sorted() are stateful intermediate operations because they require knowledge of previously processed elements to filter duplicates or order the stream. map() and filter() are stateless intermediate operations, while forEach() is a terminal operation.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "Can a subclass method in Java override a superclass method and declare a different access modifier?",
                        "No, access modifiers must remain identical during overriding",
                        "Yes, a subclass can broaden accessibility (e.g., protected to public) but cannot make it more restrictive",
                        "No, a subclass can only make accessibility more restrictive (e.g., public to private)",
                        "It is only permitted if the method is marked static",
                        "B",
                        "Under Java method overriding rules (JLS §8.4.8.3), an overriding method in a subclass cannot assign weaker (more restrictive) access privileges than the superclass method. It can maintain the same access or make it more accessible (for example, package-private to protected/public, or protected to public). Attempting to narrow accessibility (such as overriding a public method with protected or private) causes a compile-time error, enforcing the Liskov Substitution Principle so subclass instances can always fulfill the superclass contract.",
                        "Hard"));
                break;

            case "DSA":
                list.add(new Question(categoryId,
                        "What is the worst-case time complexity of QuickSort?",
                        "O(N)",
                        "O(N log N)",
                        "O(N^2)",
                        "O(log N)",
                        "C",
                        "QuickSort degrades to O(N^2) worst-case time complexity when the chosen pivot is consistently the smallest or largest element (e.g., already sorted array without random pivot).",
                        "Easy"));

                list.add(new Question(categoryId,
                        "Which data structure is primarily used to implement Breadth-First Search (BFS) in a graph?",
                        "Stack",
                        "Queue",
                        "Binary Heap",
                        "Hash Map",
                        "B",
                        "BFS explores vertices level by level, utilizing a FIFO Queue to track adjacent discovered nodes.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "What is the time complexity to retrieve (peek) the minimum element in a Min-Heap of size N without removing it?",
                        "O(1)",
                        "O(log N)",
                        "O(N)",
                        "O(N log N)",
                        "A",
                        "In a Min-Heap, the minimum element always resides at the root index (heap[0]), allowing O(1) constant time retrieval without removal. Removing (extracting) the minimum would require O(log N) time to restore the heap property via heapify.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "In a Balanced Binary Search Tree (such as AVL or Red-Black Tree), what is the search complexity for N elements?",
                        "O(1)",
                        "O(log N)",
                        "O(N)",
                        "O(N^2)",
                        "B",
                        "Self-balancing BSTs guarantee a maximum height of O(log N), making search, insertion, and deletion strictly O(log N) in worst case.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "What technique does Floyd's Cycle-Finding Algorithm use to detect a loop in a Singly Linked List in O(1) auxiliary space?",
                        "Storing visited node references in a Hash Set",
                        "Two pointers moving at different speeds (Slow by 1 step, Fast by 2 steps)",
                        "Reversing the linked list and comparing start pointers",
                        "Adding a boolean flag attribute to the node struct",
                        "B",
                        "Floyd's algorithm uses two pointers: a 'slow' pointer moving one step and a 'fast' pointer moving two steps per iteration. If a cycle exists, the fast pointer will eventually lap and meet the slow pointer in O(N) time and O(1) space.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "What is the primary difference between Memoization and Tabulation in Dynamic Programming?",
                        "Memoization is bottom-up iterative; Tabulation is top-down recursive",
                        "Memoization is top-down recursive with caching; Tabulation is bottom-up iterative using a table",
                        "Memoization always uses less memory than Tabulation",
                        "Tabulation cannot be used for multi-dimensional state spaces",
                        "B",
                        "Memoization is a top-down strategy that solves problems recursively and caches subproblem solutions on-demand. Tabulation is a bottom-up strategy that iteratively builds solutions starting from the smallest base cases.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "In Hash Tables, what is the 'Open Addressing' collision resolution technique known as Linear Probing?",
                        "Storing colliding elements in a separate linked list attached to the bucket",
                        "Checking consecutive table slots sequentially (index + 1, index + 2, ...) until an empty bucket is found",
                        "Applying a secondary hash function to calculate an offset",
                        "Dynamically doubling the table size immediately upon any collision",
                        "B",
                        "Linear Probing resolves collisions within the table array by sequentially probing the next slot (hash(k) + i) % table_size until an empty cell is located. Chaining, by contrast, stores colliding elements in an external data structure.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Which problem can be solved in O(N) time complexity using a Monotonic Stack?",
                        "Finding the Next Greater Element for every element in an array",
                        "Finding the shortest path in an unweighted graph",
                        "Sorting an arbitrary array of integers",
                        "Searching in a balanced binary search tree",
                        "A",
                        "A Monotonic Stack (maintaining elements in strictly increasing or decreasing order) allows finding the Next Greater or Next Smaller element for all array elements in linear O(N) time, as each element is pushed and popped at most once.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "Which algorithm is used to find the shortest path in a weighted graph with negative edge weights?",
                        "Dijkstra's Algorithm",
                        "Prim's Algorithm",
                        "Bellman-Ford Algorithm",
                        "Kruskal's Algorithm",
                        "C",
                        "Bellman-Ford computes single-source shortest paths on graphs with negative weight edges and can detect negative-weight cycles, whereas Dijkstra assumes non-negative weights.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "Which algorithm can determine whether a directed graph contains a cycle in O(V + E) time?",
                        "Kruskal's Minimum Spanning Tree Algorithm",
                        "Depth-First Search (DFS) tracking Back Edges via recursion stack",
                        "Binary Search on the adjacency matrix",
                        "Dijkstra's Shortest Path Algorithm",
                        "B",
                        "In a directed graph, a cycle exists if and only if a DFS traversal encounters a 'Back Edge' (an edge connecting the current vertex to an ancestor currently active in the recursion call stack). This runs in O(V + E) time.",
                        "Hard"));
                break;

            case "DBMS":
                list.add(new Question(categoryId,
                        "What does the 'I' represent in the ACID properties of DBMS transactions?",
                        "Integrity",
                        "Isolation",
                        "Indexing",
                        "Iteration",
                        "B",
                        "ACID stands for Atomicity, Consistency, Isolation, and Durability. Isolation ensures concurrent transactions execute without interfering with each other.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "A relation is in Third Normal Form (3NF) if it is in 2NF and has no:",
                        "Multi-valued dependencies",
                        "Transitive dependencies",
                        "Partial dependencies",
                        "Composite keys",
                        "B",
                        "3NF requires that no non-prime attribute is transitively dependent on the primary key (X -> Y and Y -> Z where Z is non-prime).",
                        "Medium"));

                list.add(new Question(categoryId,
                        "In standard SQL, which type of JOIN returns all records when there is a match in either the left or the right table?",
                        "INNER JOIN",
                        "LEFT JOIN",
                        "RIGHT JOIN",
                        "FULL OUTER JOIN",
                        "D",
                        "In standard SQL, a FULL OUTER JOIN combines the results of both LEFT and RIGHT joins, returning all matching rows and filling NULLs for non-matching rows on either side. Note: MySQL does not natively support FULL OUTER JOIN syntax; in MySQL it is typically achieved using a UNION of LEFT JOIN and RIGHT JOIN.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "Why are B+ Trees preferred over B Trees for disk-based database indexing?",
                        "All data records/pointers are stored exclusively in leaf nodes, enabling fast sequential range scans",
                        "B+ Trees have greater tree height than B Trees",
                        "B+ Trees consume less disk space than hash tables",
                        "B+ Trees do not require rebalancing",
                        "A",
                        "In B+ Trees, internal nodes only store search keys, allowing high branching factor, and leaf nodes form a linked list, enabling highly efficient sequential range scans.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "Which SQL constraint ensures that all values in a column are distinct and not null?",
                        "UNIQUE",
                        "CHECK",
                        "PRIMARY KEY",
                        "FOREIGN KEY",
                        "C",
                        "A PRIMARY KEY constraint uniquely identifies each record in a database table and inherently enforces both UNIQUE and NOT NULL constraints.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "What concurrency anomaly occurs when Transaction A reads uncommitted data modified by Transaction B, and Transaction B subsequently rolls back?",
                        "Phantom Read",
                        "Non-Repeatable Read",
                        "Dirty Read",
                        "Lost Update",
                        "C",
                        "A Dirty Read occurs when a transaction reads data that has been written by another concurrent uncommitted transaction. If the modifying transaction issues a ROLLBACK, the read data never logically existed in the database.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "What is the fundamental difference between a Clustered Index and a Non-Clustered Index?",
                        "A table can have multiple clustered indexes, but only one non-clustered index",
                        "The leaf nodes of a Clustered Index contain the actual physical table data rows; a Non-Clustered Index contains pointers to the data rows",
                        "Non-clustered indexes are faster for sequential range queries than clustered indexes",
                        "Clustered indexes do not use B+ Trees",
                        "B",
                        "A Clustered Index defines the physical sorting order of data rows on disk, meaning a table can have only ONE clustered index whose leaves ARE the table rows. Non-Clustered indexes are auxiliary structures storing index keys with row locators (pointers).",
                        "Medium"));

                list.add(new Question(categoryId,
                        "How does the SQL WHERE clause differ from the HAVING clause?",
                        "WHERE filters rows before aggregation; HAVING filters grouped rows after the GROUP BY clause",
                        "WHERE is used only with numeric columns; HAVING is used only with string columns",
                        "HAVING cannot be used in a query that contains GROUP BY",
                        "WHERE supports aggregate functions like SUM() and AVG(), while HAVING does not",
                        "A",
                        "WHERE filters individual record rows before grouping and aggregate calculations are performed. HAVING filters the resulting summary groups after aggregation and can evaluate aggregate conditions (e.g., HAVING COUNT(*) > 5).",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Under the Two-Phase Locking (2PL) protocol, what marks the transition from the Growing Phase to the Shrinking Phase?",
                        "The transaction commits",
                        "The transaction releases its first lock",
                        "A deadlock is detected",
                        "The transaction acquires an exclusive lock",
                        "B",
                        "In 2PL, during the Growing Phase, a transaction may acquire locks but cannot release any. The moment the transaction releases its very first lock, it enters the Shrinking Phase, where it may only release locks and can never acquire new ones. This ensures conflict serializability.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "Why is Boyce-Codd Normal Form (BCNF) strictly stronger than Third Normal Form (3NF)?",
                        "BCNF allows transitive dependencies for prime attributes",
                        "In BCNF, for every non-trivial functional dependency X -> Y, X must be a superkey without exception",
                        "BCNF eliminates multi-valued dependencies",
                        "BCNF permits composite primary keys whereas 3NF does not",
                        "B",
                        "3NF permits X -> Y if X is a superkey OR Y is a prime attribute (part of a candidate key). BCNF removes the second lenient condition: in BCNF, X must strictly be a superkey for every non-trivial functional dependency.",
                        "Hard"));
                break;

            case "Operating Systems":
                list.add(new Question(categoryId,
                        "What is the primary difference between a process and a thread?",
                        "Processes share memory space; threads have independent memory spaces",
                        "A process has its own address space; threads within a process share the address space",
                        "Threads cannot be scheduled independently by the OS kernel",
                        "Processes execute concurrently while threads can only run sequentially",
                        "B",
                        "A process is an executing instance of a program with isolated memory and resources. Threads are lightweight execution units within a process sharing code, data, and open files.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "Which of the following is NOT one of Coffman's four conditions for Deadlock?",
                        "Mutual Exclusion",
                        "Hold and Wait",
                        "Preemption Allowed",
                        "Circular Wait",
                        "C",
                        "Coffman's four conditions are: Mutual Exclusion, Hold and Wait, No Preemption, and Circular Wait. Preemption Allowed prevents deadlock.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "What is Thrashing in an Operating System?",
                        "High CPU utilization due to infinite loops",
                        "Excessive paging activity where the system spends more time swapping pages than executing instructions",
                        "Network packet collision in socket buffers",
                        "Disk defragmentation lockups",
                        "B",
                        "Thrashing occurs when virtual memory page faults happen so frequently that the OS spends nearly all its time swapping pages in and out rather than executing useful work.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Which CPU scheduling algorithm is non-preemptive and can cause the convoy effect?",
                        "Round Robin (RR)",
                        "First-Come, First-Served (FCFS)",
                        "Shortest Remaining Time First (SRTF)",
                        "Multilevel Feedback Queue",
                        "B",
                        "FCFS is non-preemptive and suffers from the convoy effect when short processes are forced to wait behind a long, CPU-intensive process.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "What is the purpose of the Translation Lookaside Buffer (TLB)?",
                        "To store frequently used CPU instructions",
                        "To cache virtual-to-physical address translations for faster paging lookup",
                        "To buffer disk I/O requests",
                        "To synchronize mutex locks across CPU cores",
                        "B",
                        "The TLB is a high-speed associative hardware cache that stores recent virtual-to-physical page table translations, avoiding extra memory accesses.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "What is the main operational difference between a Binary Semaphore and a Mutex?",
                        "A Semaphore cannot be used across threads",
                        "A Mutex has an ownership concept (only the locking thread can unlock it); a Semaphore can be signaled by any thread",
                        "A Semaphore allows only one thread, whereas a Mutex allows up to N threads",
                        "A Mutex causes busy waiting, while a Semaphore never causes busy waiting",
                        "B",
                        "A Mutex is a locking mechanism with strict thread ownership: only the thread that acquired the mutex can release it. A Binary Semaphore is a signaling mechanism: a thread waiting on a semaphore can be signaled/unlocked by a different thread.",
                        "Easy"));

                list.add(new Question(categoryId,
                        "In virtual memory systems, what is Belady's Anomaly?",
                        "Increasing physical page frames causes the page fault rate to increase under FIFO page replacement",
                        "Page faults cause infinite swap disk corruption",
                        "LRU replacement consumes more memory than the working set",
                        "The Translation Lookaside Buffer suffers a 100% miss rate",
                        "A",
                        "Belady's Anomaly is the counter-intuitive phenomenon where allocating more physical page frames results in an increase (rather than decrease) in the number of page faults for certain memory access strings under the FIFO (First-In, First-Out) page replacement algorithm.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "What is the primary function of Dijkstra's Banker's Algorithm in an Operating System?",
                        "Deadlock Detection and Recovery",
                        "Deadlock Prevention by restricting resource requests",
                        "Deadlock Avoidance by dynamically evaluating whether granting a request keeps the system in a Safe State",
                        "CPU Process Priority Scheduling",
                        "C",
                        "The Banker's Algorithm is a Deadlock Avoidance algorithm. Whenever a process requests resources, the OS simulates the allocation to test if a 'Safe State' (an execution sequence where all processes can finish) remains. If not, the request is deferred.",
                        "Medium"));

                list.add(new Question(categoryId,
                        "Which Inter-Process Communication (IPC) mechanism provides the fastest data transfer between two processes on the same machine?",
                        "Named Pipes (FIFOs)",
                        "Unix Domain Sockets",
                        "Shared Memory",
                        "Message Queues",
                        "C",
                        "Shared Memory is the fastest IPC mechanism because once the memory segment is mapped into the address spaces of the participating processes, data exchange occurs directly at memory speeds without kernel intervention, context switches, or buffer copying.",
                        "Hard"));

                list.add(new Question(categoryId,
                        "What CPU mechanism allows the operating system to safely transition from unprivileged User Mode to privileged Kernel Mode?",
                        "Direct memory write to the interrupt vector table",
                        "A hardware trap / software interrupt triggered by a system call instruction",
                        "Disabling the hardware timer chip from application code",
                        "Modifying the CPU Program Counter register directly",
                        "B",
                        "User applications invoke system calls via a software interrupt or hardware trap instruction (such as 'syscall', 'sysenter', or 'int 0x80'). The CPU hardware automatically switches the privilege level to kernel mode and transfers control to a predefined, secure OS kernel interrupt handler.",
                        "Hard"));
                break;
        }
        return list;
    }
}

