package com.medical.medical_manager.service.document;

import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.Image;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PdfDocumentGenerator {
	private static final float MARGIN = 48;
	private static final float LOGO_SIZE = 72;
	private static final Font TITLE_FONT = new Font(Font.HELVETICA, 16, Font.BOLD);
	private static final Font SECTION_FONT = new Font(Font.HELVETICA, 13, Font.BOLD);
	private static final Font BODY_FONT = new Font(Font.HELVETICA, 10);

	private final ByteArrayOutputStream output = new ByteArrayOutputStream();
	private final Document document = new Document(PageSize.A4, MARGIN, MARGIN, MARGIN, MARGIN);
	private boolean closed;

	public PdfDocumentGenerator() {
		try {
			PdfWriter.getInstance(document, output);
			document.open();
			addLogo();
		} catch (DocumentException exception) {
			throw new IllegalStateException("Could not start the PDF", exception);
		}
	}

	public void addTitle(String text) {
		addParagraph(text, TITLE_FONT, 10);
		addBlankLine();
	}

	public void addSection(String text) {
		addBlankLine();
		addParagraph(text, SECTION_FONT, 6);
	}

	public void addLine(String text) {
		addParagraph(text, BODY_FONT, 2);
	}

	public void addWrappedLine(String text) {
		addLine(text);
	}

	public void addBlankLine() {
		addParagraph(" ", BODY_FONT, 0);
	}

	public byte[] toByteArray() {
		closeDocument();
		return output.toByteArray();
	}

	private void addLogo() {
		try (InputStream input = openLogo()) {
			if (input == null) {
				return;
			}
			Image logo = Image.getInstance(input.readAllBytes());
			logo.scaleToFit(LOGO_SIZE, LOGO_SIZE);
			logo.setAlignment(Element.ALIGN_LEFT);
			document.add(logo);
			addParagraph(" ", BODY_FONT, 4);
		} catch (Exception _exception) {
			throw new RuntimeException(_exception);
		}
	}

	private InputStream openLogo() throws Exception {
		for (Path path : List.of(
				Path.of("../frontend/static/img/logo.png"),
				Path.of("frontend/static/img/logo.png")
		)) {
			if (Files.exists(path)) {
				return Files.newInputStream(path);
			}
		}
		return PdfDocumentGenerator.class.getResourceAsStream("/static/img/logo.png");
	}

	private void addParagraph(String text, Font font, float spacingAfter) {
		try {
			String paragraphText;
			if (text == null) {
				paragraphText = "";
			} else {
				paragraphText = text;
			}
			Paragraph paragraph = new Paragraph(paragraphText, font);
			paragraph.setLeading(14);
			paragraph.setSpacingAfter(spacingAfter);
			document.add(paragraph);
		} catch (DocumentException exception) {
			throw new IllegalStateException("Could not add content to the PDF", exception);
		}
	}

	private void closeDocument() {
		if (!closed) {
			document.close();
			closed = true;
		}
	}
}
