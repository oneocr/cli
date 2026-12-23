package oneocr.cli.improve;

import oneocr.api.OcrResult;

/** A page as OneOCR left it. {@code ocrImageWidth} is the width the boxes are expressed in. */
public record ImprovePage(int pageNo, OcrResult result, int ocrImageWidth) {
    /** Its lines, and after them those OneOCR read and rejected: a script it has no model for ends there. */
    OcrResult withRejected() {
        var all = new java.util.ArrayList<>(result.lines());
        all.addAll(result.rejected());
        return new OcrResult(result.text(), result.textAngle(), all);
    }
}
