package oneocr.cli.engine;

import oneocr.onnx.*;

/**
 * Opens the OCR backend, and is the only place allowed to.
 *
 * <p><b>The rule this class exists to enforce:</b> {@code oneocr.dll} loads Microsoft's own
 * {@code onnxruntime.dll} beside it, and the ONNX Runtime Java artifact loads its own bundled native
 * of the same name. Two builds of the same library in one process is undefined at best. So once one
 * backend has been opened in this JVM, the other is refused with an explanation rather than allowed
 * to fail in some unrepeatable way later. Nothing in this tool opens an engine any other way.
 *
 * <p>By default it is ONNX wherever its models are, which `oneocr-modelex` takes out of a Windows
 * installation once: it is about twice as fast as the DLL and reads as well or better. A Windows
 * machine without the models uses the DLL as before.
 */
public final class Engines {
    private static final Object LOCK = new Object();
    private static EngineChoice opened;

    private Engines() {}

    /** Whichever backend {@link EngineChoice#AUTO} means on this machine. */
    public static EngineChoice resolve(EngineChoice requested) {
        if (requested != null && requested != EngineChoice.AUTO) return requested;
        return windows() && !models() ? EngineChoice.DLL : EngineChoice.ONNX;
    }

    /** Whether the ONNX engine finds its models in their usual place. */
    static boolean models() {
        return java.nio.file.Files.exists(new ModelPaths(ModelPaths.defaultRoot()).detector());
    }

    public static boolean windows() {
        return System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("win");
    }

    /**
     * Opens an engine, or explains why it cannot be opened.
     *
     * @param requested which backend, or {@link EngineChoice#AUTO} to let the platform decide
     * @param maxLines  cap on lines per page, as both backends accept
     * @param options   how much of the ONNX pipeline to skip; ignored by the DLL backend, which has
     *                  no equivalent controls
     */
    public static OcrEngine open(EngineChoice requested, int maxLines, OcrOptions options) throws Exception {
        var choice = resolve(requested);
        claim(choice);
        return switch (choice) {
            case DLL -> new DllEngine(maxLines);
            case ONNX -> new OnnxEngine(maxLines, options);
            case AUTO -> throw new IllegalStateException("AUTO should already have been resolved");
        };
    }

    /**
     * Records that this backend's native is now in the process, refusing the other one.
     *
     * <p>Closing an engine does not release the claim, and that is not an oversight: neither native
     * can be unloaded from a JVM once loaded, so the claim describes the process for its lifetime.
     */
    static void claim(EngineChoice choice) {
        synchronized (LOCK) {
            if (opened == null) {
                opened = choice;
                return;
            }
            if (opened != choice)
                throw new IllegalStateException("this process already loaded the " + opened.label()
                        + " backend, and the " + choice.label() + " one cannot be loaded beside it: both"
                        + " bring their own build of onnxruntime's native library. Run them as separate"
                        + " processes, or pick one with --engine.");
        }
    }

    /** For tests: forgets the claim. Does not, and cannot, unload anything. */
    static void forgetClaim() {
        synchronized (LOCK) {
            opened = null;
        }
    }
}
