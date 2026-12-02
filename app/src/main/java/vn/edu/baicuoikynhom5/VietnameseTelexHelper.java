package vn.edu.baicuoikynhom5;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import java.util.HashMap;
import java.util.Map;

/**
 * Bo tro go tieng Viet Telex tu dong:
 * Tu dong chuyen doi cac ky tu Telex thanh tieng Viet co dau chuan xac theo thoi gian thuc.
 * Ho tro ca go tu ban phim may tinh (Emulator) lan ban phim ao.
 *
 * Quy tac Telex:
 * - aa -> â, aw -> ă, ee -> ê, oo -> ô, ow -> ơ, uw -> ư, uow -> ươ, dd -> đ
 * - s: sắc, f: huyền, r: hỏi, x: ngã, j: nặng, z: xóa dấu
 * - Ho tro go dau o cuoi tu (hocj, tieengs) lan go dau giua tu (hojc, bajn, vieejc)
 * - Xu ly chuan cac phu am ghep: qu (quá, quy), gi (giờ, giá, gió)
 */
public class VietnameseTelexHelper implements TextWatcher {

    private final EditText editText;
    private boolean enabled = true;
    private boolean selfChange = false;

    private boolean isDeleting = false;

    public VietnameseTelexHelper(EditText editText) {
        this.editText = editText;
    }

    public static VietnameseTelexHelper attach(EditText editText) {
        VietnameseTelexHelper helper = new VietnameseTelexHelper(editText);
        editText.addTextChangedListener(helper);
        return helper;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        isDeleting = (count > after);
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(Editable s) {
        if (!enabled || selfChange) return;

        if (isDeleting) {
            isDeleting = false;
            return;
        }

        int sel = editText.getSelectionEnd();
        if (sel <= 0) return;

        String text = s.toString();
        char lastChar = text.charAt(sel - 1);

        if (Character.isWhitespace(lastChar) || isPunctuation(lastChar)) {
            // Khi người dùng bấm phím Cách (Space) hoặc dấu câu:
            // Tự động chuyển đổi từ đứng ngay trước phím Cách thành từ tiếng Việt có dấu chuẩn xác
            int prevWordEnd = sel - 1;
            while (prevWordEnd > 0 && (Character.isWhitespace(text.charAt(prevWordEnd - 1)) || isPunctuation(text.charAt(prevWordEnd - 1)))) {
                prevWordEnd--;
            }
            if (prevWordEnd <= 0) return;

            int prevWordStart = prevWordEnd - 1;
            while (prevWordStart >= 0) {
                char c = text.charAt(prevWordStart);
                if (Character.isWhitespace(c) || isPunctuation(c)) {
                    prevWordStart++;
                    break;
                }
                prevWordStart--;
            }
            if (prevWordStart < 0) prevWordStart = 0;
            if (prevWordStart >= prevWordEnd) return;

            String prevWord = text.substring(prevWordStart, prevWordEnd);
            String accented = autoAccentWord(prevWord);
            if (!accented.equals(prevWord)) {
                selfChange = true;
                s.replace(prevWordStart, prevWordEnd, accented);
                int diff = accented.length() - prevWord.length();
                int newCursor = sel + diff;
                if (newCursor >= 0 && newCursor <= s.length()) {
                    editText.setSelection(newCursor);
                }
                selfChange = false;
            }
        } else {
            // Khi người dùng đang gõ các chữ cái trong một từ:
            // Tự động nhận diện quy tắc gõ Telex/VNI thời gian thực (vd: hocj -> học, tieengs -> tiếng, dd -> đ)
            int wordStart = sel - 1;
            while (wordStart >= 0) {
                char c = text.charAt(wordStart);
                if (Character.isWhitespace(c) || isPunctuation(c)) {
                    wordStart++;
                    break;
                }
                wordStart--;
            }
            if (wordStart < 0) wordStart = 0;
            if (wordStart >= sel) return;

            String word = text.substring(wordStart, sel);
            String converted = convertTelex(word);

            if (!converted.equals(word)) {
                selfChange = true;
                s.replace(wordStart, sel, converted);
                int newCursor = wordStart + converted.length();
                if (newCursor <= s.length()) {
                    editText.setSelection(newCursor);
                }
                selfChange = false;
            }
        }
    }

    private static boolean isPunctuation(char c) {
        return ",.!?:;\"'()[]{}<>/\\|@#$%^&*+-=_~`".indexOf(c) >= 0;
    }

    public static String convertTelex(String word) {
        if (word == null || word.length() < 2) return word;

        String res = normalizeRepeatedLetters(word);

        // 1. VNI bien doi ky tu mu va moc
        res = res.replace("a6", "â").replace("A6", "Â")
                 .replace("e6", "ê").replace("E6", "Ê")
                 .replace("o6", "ô").replace("O6", "Ô")
                 .replace("u7", "ư").replace("U7", "Ư")
                 .replace("o7", "ơ").replace("O7", "Ơ")
                 .replace("a8", "ă").replace("A8", "Ă")
                 .replace("d9", "đ").replace("D9", "Đ");

        // 2. Bien doi nguyen am kep dac biet va d/D (Telex)
        res = res.replace("uow", "ươ").replace("UOW", "ƯƠ").replace("Uow", "Ươ")
                 .replace("ưow", "ươ").replace("ƯƠw", "ƯƠ").replace("Ươw", "Ươ")
                 .replace("uaw", "ưa").replace("UAW", "ƯA").replace("Uaw", "Ưa")
                 .replace("aa", "â").replace("AA", "Â").replace("Aa", "Â")
                 .replace("aw", "ă").replace("AW", "Ă").replace("Aw", "Ă")
                 .replace("ee", "ê").replace("EE", "Ê").replace("Ee", "Ê")
                 .replace("oo", "ô").replace("OO", "Ô").replace("Oo", "Ô")
                 .replace("ow", "ơ").replace("OW", "Ơ").replace("Ow", "Ơ")
                 .replace("uw", "ư").replace("UW", "Ư").replace("Uw", "Ư")
                 .replace("dd", "đ").replace("DD", "Đ").replace("Dd", "Đ");

        // 3. Xu ly viet tat 'w':
        // - 'wa' sau phu am (vd: chwa -> chưa, mwa -> mưa, thwa -> thưa, xwa -> xưa)
        res = res.replaceAll("(?i)(?<=[bcdfghjklmnprstvx])wa", "ưa");
        // - 'w' dung sau phu am (vd: thw -> thư, tw -> tư, dw -> đư)
        res = res.replaceAll("(?i)(?<=[bcdfghjklmnprstvx])w(?=[bcdfghjklmnpqrstvwxyz0-9]|$)", "ư");
        // - 'uoc' pho bien trong tieng Viet (vd: dduoc/đuoc -> đươc, nuoc -> nươc, buoc -> bươc)
        res = res.replace("đuoc", "đươc").replace("Đuoc", "Đươc")
                 .replace("dduoc", "đươc").replace("DDuoc", "Đươc")
                 .replace("nuoc", "nươc").replace("Nuoc", "Nươc")
                 .replace("buoc", "bươc").replace("Buoc", "Bươc")
                 .replace("truoc", "trươc").replace("Truoc", "Trươc");

        // - 'iec', 'ieng', 'iet', 'ien', 'iem', 'iep' -> 'iê...' khi có dấu thanh (vd: viecj -> việc, viets -> viết)
        if (res.matches(".*(?i)[sfrxjz1-5].*")) {
            res = res.replaceAll("(?i)(?<!g)iec", "iêc")
                     .replaceAll("(?i)(?<!g)ieng", "iêng")
                     .replaceAll("(?i)(?<!g)iet", "iêt")
                     .replaceAll("(?i)(?<!g)ien", "iên")
                     .replaceAll("(?i)(?<!g)iem", "iêm")
                     .replaceAll("(?i)(?<!g)iep", "iêp");
        }

        // Xu ly 'w' dung doc lap sau nguyen am
        res = res.replace("ưw", "ư").replace("ơw", "ơ");

        // 4. Kiem tra dau thanh (Telex: s, f, r, x, j, z HOAC VNI: 1, 2, 3, 4, 5, 0)
        int tone = -1;
        int toneIndex = -1;

        // 4a. Kiem tra ky tu cuoi cung
        char lastChar = res.charAt(res.length() - 1);
        int t = getToneFromChar(lastChar);
        if (t >= 0) {
            tone = t;
            toneIndex = res.length() - 1;
        } else {
            // 4b. Kiem tra dau thanh go chen giua (sau nguyen am truoc phu am cuoi, vd hojc, bajn, vieejc, lam2)
            for (int i = 1; i < res.length() - 1; i++) {
                char prev = res.charAt(i - 1);
                char curr = res.charAt(i);
                char next = res.charAt(i + 1);
                int midTone = getToneFromChar(curr);
                if (midTone >= 0 && isVowel(prev) && !isVowel(next)) {
                    tone = midTone;
                    toneIndex = i;
                    break;
                }
            }
        }

        if (tone >= 0 && toneIndex >= 0) {
            String stem = res.substring(0, toneIndex) + res.substring(toneIndex + 1);
            String withTone = applyTone(stem, tone);
            if (!withTone.equals(stem)) {
                return withTone;
            }
        }

        return res;
    }

    private static int getToneFromChar(char c) {
        switch (c) {
            case 's': case 'S': return 1; // Sắc
            case 'f': case 'F': return 2; // Huyền
            case 'r': case 'R': return 3; // Hỏi
            case 'x': case 'X': return 4; // Ngã
            case 'j': case 'J': return 5; // Nặng
            case 'z': case 'Z': return 0; // Bỏ dấu
            // Ho tro VNI
            case '1': return 1;
            case '2': return 2;
            case '3': return 3;
            case '4': return 4;
            case '5': return 5;
            case '0': return 0;
            default: return -1;
        }
    }

    // Bang nguyen am: cot 0 = khong dau, 1 = sac, 2 = huyen, 3 = hoi, 4 = nga, 5 = nang
    private static final char[][] VOWEL_MAP = {
            {'a', 'á', 'à', 'ả', 'ã', 'ạ'},
            {'ă', 'ắ', 'ằ', 'ẳ', 'ẵ', 'ặ'},
            {'â', 'ấ', 'ầ', 'ẩ', 'ẫ', 'ậ'},
            {'e', 'é', 'è', 'ẻ', 'ẽ', 'ẹ'},
            {'ê', 'ế', 'ề', 'ể', 'ễ', 'ệ'},
            {'i', 'í', 'ì', 'ỉ', 'ĩ', 'ị'},
            {'o', 'ó', 'ò', 'ỏ', 'õ', 'ọ'},
            {'ô', 'ố', 'ồ', 'ổ', 'ỗ', 'ộ'},
            {'ơ', 'ớ', 'ờ', 'ở', 'ỡ', 'ợ'},
            {'u', 'ú', 'ù', 'ủ', 'ũ', 'ụ'},
            {'ư', 'ứ', 'ừ', 'ử', 'ữ', 'ự'},
            {'y', 'ý', 'ỳ', 'ỷ', 'ỹ', 'ỵ'},

            {'A', 'Á', 'À', 'Ả', 'Ã', 'Ạ'},
            {'Ă', 'Ắ', 'Ằ', 'Ẳ', 'Ẵ', 'Ặ'},
            {'Â', 'Ấ', 'Ầ', 'Ẩ', 'Ẫ', 'Ậ'},
            {'E', 'É', 'È', 'Ẻ', 'Ẽ', 'Ẹ'},
            {'Ê', 'Ế', 'Ề', 'Ể', 'Ễ', 'Ệ'},
            {'I', 'Í', 'Ì', 'Ỉ', 'Ĩ', 'Ị'},
            {'O', 'Ó', 'Ò', 'Ỏ', 'Õ', 'Ọ'},
            {'Ô', 'Ố', 'Ồ', 'Ổ', 'Ỗ', 'Ộ'},
            {'Ơ', 'Ớ', 'Ờ', 'Ở', 'Ỡ', 'Ợ'},
            {'U', 'Ú', 'Ù', 'Ủ', 'Ũ', 'Ụ'},
            {'Ư', 'Ứ', 'Ừ', 'Ử', 'Ữ', 'Ự'},
            {'Y', 'Ý', 'Ỳ', 'Ỷ', 'Ỹ', 'Ỵ'}
    };

    private static String applyTone(String stem, int tone) {
        if (stem == null || stem.isEmpty()) return stem;

        String lower = stem.toLowerCase();

        // Xu ly phu am ghep qu va gi
        int searchStart = 0;
        if (lower.startsWith("qu") && stem.length() > 2) {
            // 'qu' la phu am dau, nguyen am bat dau tu ky tu thu 3 (sau u)
            searchStart = 2;
        } else if (lower.startsWith("gi") && stem.length() > 2) {
            // Neu sau 'gi' con nguyen am khac (vd: gio, gia, gio, giup) -> 'gi' la phu am dau
            char nextChar = stem.charAt(2);
            if (isVowel(nextChar)) {
                searchStart = 2;
            }
        }

        // Tim tat ca cac vi tri nguyen am hop le trong stem
        int firstVowel = -1;
        int secondVowel = -1;
        int thirdVowel = -1;
        int vowelCount = 0;

        for (int i = searchStart; i < stem.length(); i++) {
            if (isVowel(stem.charAt(i))) {
                vowelCount++;
                if (firstVowel == -1) firstVowel = i;
                else if (secondVowel == -1) secondVowel = i;
                else if (thirdVowel == -1) thirdVowel = i;
            }
        }

        if (vowelCount == 0) {
            // Neu khong tim thay sau searchStart nhung co 'gi' (vd: gi, gin) -> vowel la 'i'
            if (lower.startsWith("gi")) {
                firstVowel = 1;
                vowelCount = 1;
            } else {
                return stem;
            }
        }

        // Kiem tra cau truc am tiet tieng Viet hop le (tranh bien tu tieng Anh nhu tasks, notes, fix, plans thanh co dau)
        int lastVowel = (thirdVowel != -1) ? thirdVowel : (secondVowel != -1 ? secondVowel : firstVowel);
        for (int i = firstVowel + 1; i < lastVowel; i++) {
            if (!isVowel(stem.charAt(i))) {
                return stem; // Nguyen am bi ngat quang boi phu am (vd: notes, fixes)
            }
        }
        String onset = lower.substring(0, firstVowel);
        if (!isValidVietnameseOnset(onset)) {
            return stem;
        }
        String coda = lower.substring(lastVowel + 1);
        if (!isValidVietnameseCoda(coda)) {
            return stem;
        }

        int targetIndex;
        if (vowelCount == 1) {
            targetIndex = firstVowel;
        } else if (vowelCount == 2) {
            boolean hasEndingConsonant = (secondVowel < stem.length() - 1);
            char v1 = Character.toLowerCase(removeTone(stem.charAt(firstVowel)));
            char v2 = Character.toLowerCase(removeTone(stem.charAt(secondVowel)));

            if (hasEndingConsonant) {
                targetIndex = secondVowel; // vd: tieng -> tiếng, toan -> toán, viec -> việc
            } else {
                // Khong co phu am cuoi:
                // oa, oe, uy -> danh vao am thu 2
                if ((v1 == 'o' && (v2 == 'a' || v2 == 'e')) || (v1 == 'u' && v2 == 'y')) {
                    targetIndex = secondVowel; // vd: hoa -> hoá, khoe -> khoé, thuy -> thuỷ
                } else {
                    targetIndex = firstVowel;  // vd: tia -> tía, mua -> múa, chua -> chúa, thoi -> thời
                }
            }
        } else {
            // 3 nguyen am: uyê, yêu, oai, uôi... danh vao nguyen am giua hoac e/ê
            targetIndex = secondVowel;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stem.length(); i++) {
            char c = stem.charAt(i);
            if (i == targetIndex) {
                sb.append(replaceTone(c, tone));
            } else {
                sb.append(removeTone(c));
            }
        }

        return sb.toString();
    }

    private static boolean isValidVietnameseOnset(String onset) {
        if (onset.isEmpty()) return true;
        switch (onset) {
            case "b": case "c": case "d": case "đ": case "g": case "h":
            case "k": case "l": case "m": case "n": case "p": case "q":
            case "r": case "s": case "t": case "v": case "x":
            case "ch": case "gh": case "gi": case "kh": case "ng":
            case "ngh": case "nh": case "ph": case "qu": case "th": case "tr":
                return true;
            default:
                return false;
        }
    }

    private static boolean isValidVietnameseCoda(String coda) {
        if (coda.isEmpty()) return true;
        switch (coda) {
            case "c": case "ch": case "m": case "n":
            case "ng": case "nh": case "p": case "t":
                return true;
            default:
                return false;
        }
    }

    private static boolean isVowel(char c) {
        for (char[] row : VOWEL_MAP) {
            for (char v : row) {
                if (c == v) return true;
            }
        }
        return false;
    }

    private static char removeTone(char c) {
        for (char[] row : VOWEL_MAP) {
            for (int col = 1; col < row.length; col++) {
                if (c == row[col]) return row[0];
            }
        }
        return c;
    }

    private static char replaceTone(char c, int targetTone) {
        char base = removeTone(c);
        for (char[] row : VOWEL_MAP) {
            if (row[0] == base) {
                if (targetTone >= 0 && targetTone < row.length) {
                    return row[targetTone];
                }
                return row[0];
            }
        }
        return c;
    }

    private static String normalizeRepeatedLetters(String word) {
        if (word == null || word.length() < 3) return word;
        String res = word;
        // Xu ly go trung lap phu am do unikey hoac go nhanh tren may tinh:
        res = res.replaceAll("(?i)\\bchh", "ch")
                 .replaceAll("(?i)\\bcch", "ch")
                 .replaceAll("(?i)\\btth", "th")
                 .replaceAll("(?i)\\bkkh", "kh")
                 .replaceAll("(?i)\\bnnh", "nh")
                 .replaceAll("(?i)\\bpph", "ph")
                 .replaceAll("(?i)\\bggh", "gh")
                 .replaceAll("(?i)\\bnng", "ng")
                 .replaceAll("(?i)\\bttr", "tr");
        return res;
    }

    private static final Map<String, String> COMMON_WORDS = new HashMap<>();
    static {
        // Hoc tap, thi cu
        COMMON_WORDS.put("bao", "báo");
        COMMON_WORDS.put("cao", "cáo");
        COMMON_WORDS.put("cuoi", "cuối");
        COMMON_WORDS.put("ky", "kỳ");
        COMMON_WORDS.put("nhom", "nhóm");
        COMMON_WORDS.put("hoc", "học");
        COMMON_WORDS.put("bai", "bài");
        COMMON_WORDS.put("tap", "tập");
        COMMON_WORDS.put("thi", "thi");
        COMMON_WORDS.put("on", "ôn");
        COMMON_WORDS.put("mon", "môn");
        COMMON_WORDS.put("nop", "nộp");
        COMMON_WORDS.put("kiem", "kiểm");
        COMMON_WORDS.put("tra", "tra");
        COMMON_WORDS.put("thuc", "thực");
        COMMON_WORDS.put("nghiep", "nghiệp");
        COMMON_WORDS.put("do", "đồ");
        COMMON_WORDS.put("an", "án");
        COMMON_WORDS.put("luan", "luận");
        COMMON_WORDS.put("van", "văn");
        COMMON_WORDS.put("giang", "giảng");
        COMMON_WORDS.put("vien", "viên");
        COMMON_WORDS.put("tai", "tài");
        COMMON_WORDS.put("lieu", "liệu");
        COMMON_WORDS.put("thuyet", "thuyết");
        COMMON_WORDS.put("trinh", "trình");
        COMMON_WORDS.put("lap", "lập");
        COMMON_WORDS.put("viet", "viết");
        COMMON_WORDS.put("doc", "đọc");
        COMMON_WORDS.put("sach", "sách");
        COMMON_WORDS.put("ke", "kế");
        COMMON_WORDS.put("hoach", "hoạch");
        COMMON_WORDS.put("thiet", "thiết");
        COMMON_WORDS.put("phan", "phản");
        COMMON_WORDS.put("bien", "biện");

        // Cong viec & Trang thai
        COMMON_WORDS.put("cong", "công");
        COMMON_WORDS.put("viec", "việc");
        COMMON_WORDS.put("chua", "chưa");
        COMMON_WORDS.put("xong", "xong");
        COMMON_WORDS.put("da", "đã");
        COMMON_WORDS.put("se", "sẽ");
        COMMON_WORDS.put("dang", "đang");
        COMMON_WORDS.put("hoan", "hoàn");
        COMMON_WORDS.put("thanh", "thành");
        COMMON_WORDS.put("quan", "quản");
        COMMON_WORDS.put("ly", "lý");
        COMMON_WORDS.put("du", "dự");
        COMMON_WORDS.put("hop", "họp");
        COMMON_WORDS.put("lam", "làm");
        COMMON_WORDS.put("di", "đi");
        COMMON_WORDS.put("ve", "về");
        COMMON_WORDS.put("den", "đến");
        COMMON_WORDS.put("duoc", "được");
        COMMON_WORDS.put("can", "cần");
        COMMON_WORDS.put("phai", "phải");
        COMMON_WORDS.put("chuan", "chuẩn");
        COMMON_WORDS.put("bi", "bị");
        COMMON_WORDS.put("lien", "liên");
        COMMON_WORDS.put("he", "hệ");
        COMMON_WORDS.put("gui", "gửi");
        COMMON_WORDS.put("nhan", "nhận");
        COMMON_WORDS.put("xem", "xem");
        COMMON_WORDS.put("sua", "sửa");
        COMMON_WORDS.put("xoa", "xóa");
        COMMON_WORDS.put("them", "thêm");
        COMMON_WORDS.put("moi", "mới");
        COMMON_WORDS.put("cu", "cũ");

        // Thoi gian
        COMMON_WORDS.put("ngay", "ngày");
        COMMON_WORDS.put("thang", "tháng");
        COMMON_WORDS.put("nam", "năm");
        COMMON_WORDS.put("gio", "giờ");
        COMMON_WORDS.put("phut", "phút");
        COMMON_WORDS.put("sang", "sáng");
        COMMON_WORDS.put("trua", "trưa");
        COMMON_WORDS.put("chieu", "chiều");
        COMMON_WORDS.put("toi", "tối");
        COMMON_WORDS.put("dem", "đêm");
        COMMON_WORDS.put("hom", "hôm");
        COMMON_WORDS.put("nay", "nay");
        COMMON_WORDS.put("mai", "mai");
        COMMON_WORDS.put("tuan", "tuần");
        COMMON_WORDS.put("nhac", "nhắc");
        COMMON_WORDS.put("nho", "nhở");
        COMMON_WORDS.put("qua", "quá");
        COMMON_WORDS.put("han", "hạn");
        COMMON_WORDS.put("som", "sớm");
        COMMON_WORDS.put("muon", "muộn");
        COMMON_WORDS.put("dung", "đúng");

        // Doi song & Bo tro
        COMMON_WORDS.put("cho", "chợ");
        COMMON_WORDS.put("mua", "mua");
        COMMON_WORDS.put("an", "ăn");
        COMMON_WORDS.put("uong", "uống");
        COMMON_WORDS.put("ngu", "ngủ");
        COMMON_WORDS.put("the", "thể");
        COMMON_WORDS.put("duc", "dục");
        COMMON_WORDS.put("chay", "chạy");
        COMMON_WORDS.put("bo", "bộ");
        COMMON_WORDS.put("nha", "nhà");
        COMMON_WORDS.put("ban", "bạn");
        COMMON_WORDS.put("co", "có");
        COMMON_WORDS.put("khong", "không");
        COMMON_WORDS.put("va", "và");
        COMMON_WORDS.put("rat", "rất");
        COMMON_WORDS.put("tot", "tốt");
        COMMON_WORDS.put("dep", "đẹp");
        COMMON_WORDS.put("lon", "lớn");
        COMMON_WORDS.put("de", "dễ");
        COMMON_WORDS.put("kho", "khó");
        COMMON_WORDS.put("nhanh", "nhanh");
        COMMON_WORDS.put("cham", "chậm");
        COMMON_WORDS.put("nhieu", "nhiều");
        COMMON_WORDS.put("it", "ít");
        COMMON_WORDS.put("dinh", "định");
        COMMON_WORDS.put("giao", "giao");
        COMMON_WORDS.put("dien", "diện");
        COMMON_WORDS.put("tinh", "tính");
        COMMON_WORDS.put("nang", "năng");
        COMMON_WORDS.put("dau", "dấu");
        COMMON_WORDS.put("chu", "chữ");
        COMMON_WORDS.put("chuong", "chuông");
        COMMON_WORDS.put("thong", "thông");
        COMMON_WORDS.put("tien", "tiến");
        COMMON_WORDS.put("chuc", "chức");
        COMMON_WORDS.put("loi", "lỗi");
        COMMON_WORDS.put("giua", "giữa");
        COMMON_WORDS.put("diem", "điểm");
        COMMON_WORDS.put("danh", "danh");
        COMMON_WORDS.put("cau", "câu");
        COMMON_WORDS.put("hoi", "hỏi");
        COMMON_WORDS.put("hanh", "hành");
        COMMON_WORDS.put("nhiem", "nhiệm");
        COMMON_WORDS.put("vu", "vụ");
        COMMON_WORDS.put("khoa", "khoa");
        COMMON_WORDS.put("lop", "lớp");
        COMMON_WORDS.put("truong", "trường");
        COMMON_WORDS.put("nganh", "ngành");
        COMMON_WORDS.put("huong", "hướng");
        COMMON_WORDS.put("dan", "dẫn");
        COMMON_WORDS.put("thay", "thầy");
        COMMON_WORDS.put("thao", "thảo");
        COMMON_WORDS.put("muc", "mục");
        COMMON_WORDS.put("trang", "trạng");
        COMMON_WORDS.put("thai", "thái");
        COMMON_WORDS.put("uu", "ưu");
        COMMON_WORDS.put("thap", "thấp");
        COMMON_WORDS.put("trung", "trung");
        COMMON_WORDS.put("binh", "bình");
        COMMON_WORDS.put("ung", "ứng");
        COMMON_WORDS.put("khoan", "khoản");
        COMMON_WORDS.put("mat", "mật");
        COMMON_WORDS.put("khau", "khẩu");
        COMMON_WORDS.put("lai", "lại");
        COMMON_WORDS.put("bat", "bắt");
        COMMON_WORDS.put("trong", "trọng");
        COMMON_WORDS.put("com", "cơm");
        COMMON_WORDS.put("nuoc", "nước");
        COMMON_WORDS.put("day", "dậy");
        COMMON_WORDS.put("giat", "giặt");
        COMMON_WORDS.put("ao", "áo");
        COMMON_WORDS.put("don", "dọn");
        COMMON_WORDS.put("gap", "gặp");
        COMMON_WORDS.put("ca", "cà");
        COMMON_WORDS.put("phe", "phê");
        COMMON_WORDS.put("que", "quê");
        COMMON_WORDS.put("tham", "thăm");
        COMMON_WORDS.put("me", "mẹ");
        COMMON_WORDS.put("anh", "anh");
        COMMON_WORDS.put("chi", "chị");
        COMMON_WORDS.put("em", "em");
    }

    /**
     * Tự động nhận diện và thêm dấu tiếng Việt cho một từ đơn lẻ.
     * Áp dụng:
     * 1. Quy tắc Telex nếu từ chứa ký tự gõ kiểu Telex (vd: hocj -> học, chuaw -> chưa, vieecj -> việc)
     * 2. Tra cứu từ điển tiếng Việt thông dụng (vd: bao -> báo, cao -> cáo, cuoi -> cuối, ky -> kỳ)
     */
    public static String autoAccentWord(String rawWord) {
        if (rawWord == null || rawWord.isEmpty()) return rawWord;

        // 1. Thử tra cứu từ điển tiếng Việt thông dụng trước
        String lower = rawWord.toLowerCase();
        if (COMMON_WORDS.containsKey(lower)) {
            String accented = COMMON_WORDS.get(lower);
            // Giữ nguyên dạng in hoa đầu từ hoặc toàn bộ từ
            if (Character.isUpperCase(rawWord.charAt(0))) {
                if (rawWord.length() > 1 && Character.isUpperCase(rawWord.charAt(1))) {
                    accented = accented.toUpperCase();
                } else {
                    accented = Character.toUpperCase(accented.charAt(0)) + accented.substring(1);
                }
            }
            return accented;
        }

        // 2. Thử giải mã Telex nếu người dùng gõ có phím dấu Telex
        String telexWord = convertTelex(rawWord);
        if (!telexWord.equals(rawWord)) {
            return telexWord;
        }

        return rawWord;
    }

    /**
     * Tự động thêm dấu thông minh cho cả câu văn / cụm từ.
     * Chuyển "Bao cao cuoi ky nhom 5" -> "Báo cáo cuối kỳ nhóm 5".
     */
    public static String autoAccentSentence(String text) {
        if (text == null || text.trim().isEmpty()) return text;

        StringBuilder result = new StringBuilder();
        int len = text.length();
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c) || isPunctuation(c)) {
                result.append(c);
                i++;
                continue;
            }

            int wordStart = i;
            while (i < len && !Character.isWhitespace(text.charAt(i)) && !isPunctuation(text.charAt(i))) {
                i++;
            }
            String rawWord = text.substring(wordStart, i);
            result.append(autoAccentWord(rawWord));
        }

        return result.toString();
    }

    /**
     * Bỏ dấu tiếng Việt (chuyển có dấu -> không dấu) phục vụ tìm kiếm thông minh:
     * "Học tập" -> "hoc tap"
     * "Đồ án tốt nghiệp" -> "do an tot nghiep"
     */
    public static String stripAccents(String s) {
        if (s == null) return "";
        String normalized = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        String result = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        result = result.replace('đ', 'd').replace('Đ', 'd');
        return result.toLowerCase(java.util.Locale.ROOT).trim();
    }
}


