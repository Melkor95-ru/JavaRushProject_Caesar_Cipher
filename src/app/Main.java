package app;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {
    /**
     * Алфавит и знаки препинания. Храним в массиве.
     */
    private static final char[] ALPHABET = new char[]{'а', 'б', 'в', 'г', 'д', 'е', 'ё', 'ж', 'з', 'и', 'й', 'к', 'л', 'м',
            'н', 'о', 'п', 'р', 'с', 'т', 'у', 'ф', 'х', 'ц', 'ч', 'ш', 'щ', 'ъ', 'ы', 'ь', 'э', 'ю', 'я', '.', ',',
            '«', '»', '"', '\'', ':', '!', '?', ' '};
    /**
     * Данный массив хранит контрольные слова для определения корректности расшифровки методом подбора.
     */

    public static Set<String> controlWord = new HashSet<>(Arrays.asList("не","что","быть","на","он",
            "она","как","его","они","её","их","себя","чем","всё","этим","который","между","более","также","но","должны",
            "там","только","очень","когда","где","почему","зачем","потому","здесь","теперь","тогда","потом","назад",
            "дальше","вокруг","внутри","вверх","вниз","вперёд","мимо","через","против","около","возле","рядом","мало",
            "много","один","два","три","четыре","пять","шесть","семь","восемь","девять","десять","первый","второй",
            "третий","хороший","плохой","большой","маленький","новый","старый","добрый","злой","светлый","тёмный",
            "чистый","грязный","высокий","низкий","толстый","тонкий","быстрый","медленный","лёгкий","тяжёлый","правый"
            ,"левый","прямой","время","человек","жизнь","работа","год","дело","день","рука","раз","слово","друг","глаз", "начале"));

    private static Path filePath;
    public static String messageForVoidPath;



    public static void main(String[] args) {

        start();

    }


    /**
     * Метод создает шифр, принимает в качестве параметра число offset, на которое необходимо сдвинуть значения.
     * Offset не может принимать значения меньше 1 и больше чем 42. В противном случае сгенерируется IllegalArgumentException.
     * Возвращает Map. Каждый ключ Map является символом оригинального алфавита, а значение является зашифрованным символом.
     */
    public static Map<Character,Character> createCipher(int offset){

        if(offset < 1 || offset > 42){
            throw new IllegalArgumentException("Значение должно лежать в диапазоне от 1 до 42. Введите новое значение");
        }

        Map<Character,Character> cipher = new HashMap<>();
            int borderOffset = ALPHABET.length - offset;
            for (int i = 0, j = 0; i < ALPHABET.length; i++) {
                if (i >= borderOffset) {
                    cipher.put(ALPHABET[i], ALPHABET[j]);
                    j++;
                } else cipher.put(ALPHABET[i], ALPHABET[i + offset]);
            }
        return cipher;
    }

    /**
     * Метод запускает программу и взаимодействует с пользователем.
     */
    public static void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Приветствую Вас в программе \"The Caesar cipher\"\nЧто бы Вы хотели сделать?");
            System.out.println("1 -- зашифровать сообщение");
            System.out.println("2 -- расшифровать сообщение по ключу");
            System.out.println("3 -- расшифровать сообщение методом подбора (brute-force)");
            System.out.println("4 -- выйти из приложения");
            String notAnswer;
            int answer;
            while (scanner.hasNext()) {
                if (scanner.hasNextInt()) {
                    answer = scanner.nextInt();
                    scanner.nextLine();
                    if (answer == 1 || answer == 2 || answer == 3) {
                        System.out.println("Введите путь к файлу");
                        int validPath;
                        do {
                            String userPath = scanner.nextLine();
                            validPath = isValidPath(userPath);
                            if (validPath < 0) {
                                System.out.println(messageForVoidPath);
                            } else {
                                if (answer == 1) {
                                    System.out.println("Файл найден, введите ключ-шифр:");
                                    int keyCipher = scanner.nextInt();
                                    encrypt(keyCipher);
                                    System.out.println("Файл зашифрован. Введите новую команду.");
                                    return;
                                }
                                if (answer == 2){
                                    System.out.println("Файл найден, введите ключ-шифр:");
                                    int keyCipher = scanner.nextInt();
                                    decoding(keyCipher);
                                    System.out.println("Файл расшифрован. Введите новую команду.");
                                }
                                if (answer == 3){
                                    System.out.println("Файл найден.");
                                    int key = decodingBruteForce();
                                    System.out.println("Файл расшифрован. Наиболее подходящий ключ: " + key);
                                    System.out.println("Введите новую команду.");
                                }
                            }
                        } while (validPath < 0);
                    } else if (answer == 4) {
                        System.out.println("Выход из приложения");
                        return;
                    } else System.out.println(answer + " Неизвестная команда. Повторите попытку.");
                } else {
                    notAnswer = scanner.nextLine();
                    System.out.println(notAnswer + " Неизвестная команда. Повторите попытку.");

                }
            }
        }
    }


    /**
     * Метод проверяет путь к файлу. Возвращает значение -1 если файл не существует, если указан некорректный путь к файлу.
     * Принимает значение отличное от -1, если файл найден.
     */
    public static int isValidPath(String userPath) {
        StringBuilder stringBuilder = new StringBuilder(userPath.toLowerCase());
        int i = stringBuilder.indexOf("c:\\");
        if (i == -1) {
            i = stringBuilder.indexOf("d:\\");
        }
        filePath = Path.of(userPath);

        if (!Files.exists(filePath)) {
            messageForVoidPath = "Файл не существует";
            i = -1;}

        if (!Files.isRegularFile(filePath)) {
            messageForVoidPath = "Неправильно указан путь к файлу";
            i = -1;}

        if (!filePath.isAbsolute()) {
            messageForVoidPath = "Неправильно указан путь к файлу";
            i = -1;}

        try {
            if (Files.size(filePath) == 0){
                messageForVoidPath = "файл пуст.";
                i = -1;}

        } catch (IOException e) {
            messageForVoidPath = "Файл не существует.";
        }
        return i;
    }

    /**
     * Метод шифрует текст. Принимает в параметрах ключ к шифрованию, который представляет собой число сдвигов алфавита.
     * После шифровки создает новый зашифрованный файл в той же директории.
     */
    public static void encrypt(int keyCipher){
        Map<Character,Character> cipher = createCipher(keyCipher);
        try {
            List<String> textByLine = Files.readAllLines(filePath);
            List<String> encryptTextByLine = new ArrayList<>();
            for (String str: textByLine){
                char[] a = str.toCharArray();
                for (int i =0; i < a.length; i++){
                    if (cipher.get(a[i]) != null) a[i] = cipher.get(a[i]);
                }
                encryptTextByLine.add(new String(a));
            }
            Path outFile = filePath.getParent().resolve("Encrypt_text.txt");
            Files.write(outFile,encryptTextByLine);

        } catch (IOException e) {
            System.out.println("Что-то пошло не так.");
        }
    }

    /**
     * Метод расшифровывает файл, принимает в качестве аргумента ключ для расшифровки.
     */
    public static void decoding(int keyCipher){
        Map<Character,Character> cipher = createCipher(keyCipher);
        Map<Character,Character> unCipher = new HashMap<>();

        for (Map.Entry<Character,Character> entry : cipher.entrySet()){
            unCipher.put(entry.getValue(), entry.getKey());
        }
        try {
            List<String> textByLine = Files.readAllLines(filePath);
            List<String> encryptTextByLine = new ArrayList<>();
            for (String str: textByLine){
                char[] a = str.toCharArray();
                for (int i =0; i < a.length; i++){
                    if (unCipher.get(a[i]) != null) a[i] = unCipher.get(a[i]);
                }
                encryptTextByLine.add(new String(a));
            }
            Path outFile = filePath.getParent().resolve("Decoding_text.txt");
            Files.write(outFile,encryptTextByLine);

        } catch (IOException e) {
            System.out.println("Что-то пошло не так.");
        }
    }


    /**
     * Метод расшифровывает текст при помощи подбора. Возвращает наиболее подходящий ключ (тип int).
     */
    public static int decodingBruteForce() {
        int key = 0;
        List<Integer> matches = new ArrayList<>(42);
        for (int count = 1; count < 43; count++) {
            Map<Character, Character> cipher = createCipher(count);
            Map<Character, Character> unCipher = new HashMap<>();
            for (Map.Entry<Character, Character> entry : cipher.entrySet()) {
                unCipher.put(entry.getValue(), entry.getKey());
            }

            try {
                List<String> textByLine = Files.readAllLines(filePath);
                List<String> encryptTextByLine = new ArrayList<>();

                for (String str : textByLine) {
                    char[] a = str.toCharArray();
                    for (int i = 0; i < a.length; i++) {
                        if (unCipher.get(a[i]) != null) a[i] = unCipher.get(a[i]);
                    }
                    encryptTextByLine.add(new String(a));
                }
                StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(cipher.get(' '));
                    stringBuilder.append(cipher.get('?'));
                    stringBuilder.append(cipher.get('!'));
                    stringBuilder.append(cipher.get(':'));
                    stringBuilder.append(cipher.get('.'));
                    stringBuilder.append(cipher.get(','));
                    stringBuilder.append(cipher.get('"'));
                    stringBuilder.append(cipher.get('\''));
                    stringBuilder.append(cipher.get('«'));
                    stringBuilder.append(cipher.get('»'));
                String delimiters = new String(stringBuilder);

                matches.add(isDecoding(encryptTextByLine, delimiters));

                if (matches.size() == 42) {
                    int index = matches.indexOf(Collections.max(matches));
                    key = index;
                    decoding(index+1);
                }
            } catch (IOException e) {
                System.out.println("Что-то пошло не так.");
            }
        }
        return key;
    }

    /**
     * Метод проверяет, содержат ли строки контрольные слова. На вход принимает список строк, возвращает количество совпадений.
     */
    public static int isDecoding (List<String> list, String delimiters){
        int count = 0;
        for (String str : list){
            StringTokenizer stringTokenizer = new StringTokenizer(str, delimiters);
            while (stringTokenizer.hasMoreTokens()){
                if (controlWord.contains(stringTokenizer.nextToken())){
                    count++;
                }
            }
        }
        return count;
    }

}