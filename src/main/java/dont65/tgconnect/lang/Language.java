package dont65.tgconnect.lang;

/** Языки мода. @author Dont65 */
public enum Language {
    RU("ru"),
    EN("en");

    public final String code;

    Language(String code) {
        this.code = code;
    }

    public static Language byCode(String code) {
        return EN.code.equalsIgnoreCase(code) ? EN : RU;
    }
}
