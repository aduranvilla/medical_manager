package com.medical.medical_manager.service.document;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.DeflaterOutputStream;

public class PdfTextDocument {
	private static final int PAGE_WIDTH = 595;
	private static final int PAGE_HEIGHT = 842;
	private static final int MARGIN = 48;
	private static final int LINE_HEIGHT = 14;
	private static final int MIN_Y = 56;
	private static final int MAX_CHARS = 88;
	private static final int LOGO_SIZE = 72;

	private final List<StringBuilder> pages = new ArrayList<>();
	private final PdfImage logo;
	private int currentY = PAGE_HEIGHT - MARGIN;

	public PdfTextDocument() {
		newPage();
		logo = loadLogo();
		addLogo();
	}

	public void addTitle(String text) {
		addLine(text, 16);
		addBlankLine();
	}

	public void addSection(String text) {
		addBlankLine();
		addLine(text, 13);
	}

	public void addLine(String text) {
		addLine(text, 10);
	}

	public void addWrappedLine(String text) {
		String remaining = text == null ? "" : text;
		while (remaining.length() > MAX_CHARS) {
			int split = remaining.lastIndexOf(' ', MAX_CHARS);
			if (split < 1) {
				split = MAX_CHARS;
			}
			addLine(remaining.substring(0, split));
			remaining = remaining.substring(split).trim();
		}
		addLine(remaining);
	}

	public void addBlankLine() {
		currentY -= LINE_HEIGHT;
		ensureSpace();
	}

	public byte[] toByteArray() {
		try {
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			List<byte[]> objects = new ArrayList<>();
			int pageCount = pages.size();
			int pagesObjectId = 2;
			int fontObjectId = 3;
			int firstPageObjectId = 4;
			int logoObjectId = firstPageObjectId + (pageCount * 2);

			objects.add("<< /Type /Catalog /Pages 2 0 R >>\n".getBytes(StandardCharsets.ISO_8859_1));

			StringBuilder kids = new StringBuilder();
			for (int index = 0; index < pageCount; index++) {
				kids.append(firstPageObjectId + (index * 2)).append(" 0 R ");
			}
			objects.add(("<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>\n").getBytes(StandardCharsets.ISO_8859_1));
			objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\n".getBytes(StandardCharsets.ISO_8859_1));

			for (int index = 0; index < pageCount; index++) {
				int pageObjectId = firstPageObjectId + (index * 2);
				int contentObjectId = pageObjectId + 1;
				String imageResource = logo == null ? "" : " /XObject << /Logo " + logoObjectId + " 0 R >>";
				String pageObject = "<< /Type /Page /Parent " + pagesObjectId + " 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT
						+ "] /Resources << /Font << /F1 " + fontObjectId + " 0 R >>" + imageResource + " >> /Contents "
						+ contentObjectId + " 0 R >>\n";
				byte[] content = pages.get(index).toString().getBytes(StandardCharsets.ISO_8859_1);
				String contentObject = "<< /Length " + content.length + " >>\nstream\n"
						+ pages.get(index)
						+ "endstream\n";
				objects.add(pageObject.getBytes(StandardCharsets.ISO_8859_1));
				objects.add(contentObject.getBytes(StandardCharsets.ISO_8859_1));
			}
			if (logo != null) {
				objects.add(logo.toPdfObject());
			}

			output.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
			List<Integer> offsets = new ArrayList<>();
			for (int index = 0; index < objects.size(); index++) {
				offsets.add(output.size());
				output.write((index + 1 + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
				output.write(objects.get(index));
				output.write("endobj\n".getBytes(StandardCharsets.ISO_8859_1));
			}

			int xrefOffset = output.size();
			output.write(("xref\n0 " + (objects.size() + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
			output.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
			for (int offset : offsets) {
				output.write(String.format("%010d 00000 n \n", offset).getBytes(StandardCharsets.ISO_8859_1));
			}
			output.write(("trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
					+ xrefOffset + "\n%%EOF\n").getBytes(StandardCharsets.ISO_8859_1));
			return output.toByteArray();
		} catch (Exception exception) {
			throw new IllegalStateException("Could not generate the PDF", exception);
		}
	}

	private void addLine(String text, int fontSize) {
		ensureSpace();
		currentPage().append("BT /F1 ")
				.append(fontSize)
				.append(" Tf ")
				.append(MARGIN)
				.append(" ")
				.append(currentY)
				.append(" Td (")
				.append(escape(text))
				.append(") Tj ET\n");
		currentY -= LINE_HEIGHT;
	}

	private void addLogo() {
		if (logo == null) {
			return;
		}
		int logoY = PAGE_HEIGHT - MARGIN - LOGO_SIZE;
		currentPage().append("q ")
				.append(LOGO_SIZE)
				.append(" 0 0 ")
				.append(LOGO_SIZE)
				.append(" ")
				.append(MARGIN)
				.append(" ")
				.append(logoY)
				.append(" cm /Logo Do Q\n");
		currentY = logoY - 18;
	}

	private void ensureSpace() {
		if (currentY < MIN_Y) {
			newPage();
		}
	}

	private void newPage() {
		pages.add(new StringBuilder());
		currentY = PAGE_HEIGHT - MARGIN;
	}

	private StringBuilder currentPage() {
		return pages.get(pages.size() - 1);
	}

	private String escape(String text) {
		return (text == null ? "" : text)
				.replace("\\", "\\\\")
				.replace("(", "\\(")
				.replace(")", "\\)");
	}

	private PdfImage loadLogo() {
		try (InputStream input = openLogo()) {
			if (input == null) {
				return null;
			}
			BufferedImage source = ImageIO.read(input);
			if (source == null) {
				return null;
			}

			BufferedImage scaled = scaleLogo(source);
			ByteArrayOutputStream raw = new ByteArrayOutputStream();
			for (int row = 0; row < LOGO_SIZE; row++) {
				for (int column = 0; column < LOGO_SIZE; column++) {
					int rgb = scaled.getRGB(column, row);
					raw.write((rgb >> 16) & 0xFF);
					raw.write((rgb >> 8) & 0xFF);
					raw.write(rgb & 0xFF);
				}
			}

			ByteArrayOutputStream compressed = new ByteArrayOutputStream();
			try (DeflaterOutputStream deflater = new DeflaterOutputStream(compressed)) {
				deflater.write(raw.toByteArray());
			}
			return new PdfImage(LOGO_SIZE, LOGO_SIZE, compressed.toByteArray());
		} catch (Exception _exception) {
			return null;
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
		return PdfTextDocument.class.getResourceAsStream("/static/img/logo.png");
	}

	private BufferedImage scaleLogo(BufferedImage source) {
		BufferedImage scaled = new BufferedImage(LOGO_SIZE, LOGO_SIZE, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = scaled.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		graphics.setColor(java.awt.Color.WHITE);
		graphics.fillRect(0, 0, LOGO_SIZE, LOGO_SIZE);
		graphics.drawImage(source, 0, 0, LOGO_SIZE, LOGO_SIZE, null);
		graphics.dispose();
		return scaled;
	}

	private record PdfImage(int width, int height, byte[] data) {
		byte[] toPdfObject() {
			try {
				ByteArrayOutputStream output = new ByteArrayOutputStream();
				output.write(("<< /Type /XObject /Subtype /Image /Width " + width
						+ " /Height " + height
						+ " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length "
						+ data.length + " >>\nstream\n").getBytes(StandardCharsets.ISO_8859_1));
				output.write(data);
				output.write("\nendstream\n".getBytes(StandardCharsets.ISO_8859_1));
				return output.toByteArray();
			} catch (Exception exception) {
				throw new IllegalStateException("Could not generate the PDF image", exception);
			}
		}
	}
}
