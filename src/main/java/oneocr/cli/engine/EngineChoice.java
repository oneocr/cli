package oneocr.cli.engine;

/** Which OCR backend to use. */
public enum EngineChoice {
    /** ONNX where its models are, otherwise the DLL on Windows. The default, and almost always the right answer. */
    AUTO,

    /** Microsoft's {@code oneocr.dll} through the FFM binding. Windows only. */
    DLL,

    /** The same models over ONNX Runtime and our own native kernels. Works everywhere; the only option off Windows. */
    ONNX;

    public String label() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
