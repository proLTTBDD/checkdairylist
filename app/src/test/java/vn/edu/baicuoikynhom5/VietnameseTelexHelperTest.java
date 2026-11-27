package vn.edu.baicuoikynhom5;

import org.junit.Test;
import static org.junit.Assert.*;

public class VietnameseTelexHelperTest {

    @Test
    public void testTelexConversions() {
        assertEquals("học", VietnameseTelexHelper.convertTelex("hocj"));
        assertEquals("học", VietnameseTelexHelper.convertTelex("hojc"));
        assertEquals("học", VietnameseTelexHelper.convertTelex("hoc5"));
        assertEquals("tiếng", VietnameseTelexHelper.convertTelex("tieengs"));
        assertEquals("tiếng", VietnameseTelexHelper.convertTelex("tieesng"));
        assertEquals("việc", VietnameseTelexHelper.convertTelex("vieecj"));
        assertEquals("việc", VietnameseTelexHelper.convertTelex("vieejc"));
        assertEquals("việc", VietnameseTelexHelper.convertTelex("viec5"));
        assertEquals("tôi", VietnameseTelexHelper.convertTelex("tooi"));
        assertEquals("tôi", VietnameseTelexHelper.convertTelex("to6i"));
        assertEquals("đo", VietnameseTelexHelper.convertTelex("ddo"));
        assertEquals("đang", VietnameseTelexHelper.convertTelex("ddang"));
        assertEquals("ngày", VietnameseTelexHelper.convertTelex("ngayf"));
        assertEquals("ngày", VietnameseTelexHelper.convertTelex("ngay2"));
        assertEquals("làm", VietnameseTelexHelper.convertTelex("lamf"));
        assertEquals("làm", VietnameseTelexHelper.convertTelex("lam2"));
        assertEquals("giờ", VietnameseTelexHelper.convertTelex("giowf"));
        assertEquals("quá", VietnameseTelexHelper.convertTelex("quas"));
        assertEquals("quá", VietnameseTelexHelper.convertTelex("qua1"));
        assertEquals("bạn", VietnameseTelexHelper.convertTelex("bajn"));
        assertEquals("bạn", VietnameseTelexHelper.convertTelex("banj"));
        assertEquals("bạn", VietnameseTelexHelper.convertTelex("ban5"));
        assertEquals("thời", VietnameseTelexHelper.convertTelex("thowif"));
        assertEquals("được", VietnameseTelexHelper.convertTelex("dduowcj"));
        assertEquals("được", VietnameseTelexHelper.convertTelex("dduocj"));
        assertEquals("được", VietnameseTelexHelper.convertTelex("dduowjc"));
        assertEquals("muốn", VietnameseTelexHelper.convertTelex("muoons"));
        assertEquals("cuối", VietnameseTelexHelper.convertTelex("cuoois"));
        assertEquals("chưa", VietnameseTelexHelper.convertTelex("chuaw"));
        assertEquals("chưa", VietnameseTelexHelper.convertTelex("chwa"));
        assertEquals("chưa", VietnameseTelexHelper.convertTelex("chhuaw"));
        assertEquals("thư", VietnameseTelexHelper.convertTelex("thw"));
        assertEquals("mưa", VietnameseTelexHelper.convertTelex("muaw"));
        assertEquals("mưa", VietnameseTelexHelper.convertTelex("mwa"));
        // Tu tieng Anh khong bi bien thanh co dau khi go Telex
        assertEquals("tasks", VietnameseTelexHelper.convertTelex("tasks"));
        assertEquals("notes", VietnameseTelexHelper.convertTelex("notes"));
        assertEquals("apps", VietnameseTelexHelper.convertTelex("apps"));
        assertEquals("bugs", VietnameseTelexHelper.convertTelex("bugs"));
        assertEquals("fixes", VietnameseTelexHelper.convertTelex("fixes"));
        assertEquals("lists", VietnameseTelexHelper.convertTelex("lists"));
        assertEquals("plans", VietnameseTelexHelper.convertTelex("plans"));
        assertEquals("spring", VietnameseTelexHelper.convertTelex("spring"));
    }

    @Test
    public void testAutoAccentSentence() {
        assertEquals("Báo cáo cuối kỳ nhóm 5", VietnameseTelexHelper.autoAccentSentence("Bao cao cuoi ky nhom 5"));
        assertEquals("chưa", VietnameseTelexHelper.autoAccentSentence("chuaw"));
        assertEquals("học bài tập", VietnameseTelexHelper.autoAccentSentence("hoc bai tap"));
        assertEquals("ôn thi môn lập trình", VietnameseTelexHelper.autoAccentSentence("on thi mon lap trinh"));
        assertEquals("họp nhóm chuẩn bị phản biện", VietnameseTelexHelper.autoAccentSentence("hop nhom chuan bi phan bien"));
        assertEquals("uống cà phê và đọc sách", VietnameseTelexHelper.autoAccentSentence("uong ca phe va doc sach"));
    }

    @Test
    public void testAutoAccentWord() {
        assertEquals("báo", VietnameseTelexHelper.autoAccentWord("bao"));
        assertEquals("Báo", VietnameseTelexHelper.autoAccentWord("Bao"));
        assertEquals("cáo", VietnameseTelexHelper.autoAccentWord("cao"));
        assertEquals("cuối", VietnameseTelexHelper.autoAccentWord("cuoi"));
        assertEquals("kỳ", VietnameseTelexHelper.autoAccentWord("ky"));
        assertEquals("nhóm", VietnameseTelexHelper.autoAccentWord("nhom"));
        assertEquals("học", VietnameseTelexHelper.autoAccentWord("hocj"));
        assertEquals("việc", VietnameseTelexHelper.autoAccentWord("vieecj"));
        assertEquals("chuẩn", VietnameseTelexHelper.autoAccentWord("chuan"));
        assertEquals("bị", VietnameseTelexHelper.autoAccentWord("bi"));
    }
}

