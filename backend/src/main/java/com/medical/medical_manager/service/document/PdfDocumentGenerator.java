package com.medical.medical_manager.service.document;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;

@Service
public class PdfDocumentGenerator {
	public byte[] generate(String html) {
		try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
			PdfRendererBuilder builder = new PdfRendererBuilder();
			builder.useFastMode();
			builder.withHtmlContent(html, null);
			builder.toStream(output);
			builder.run();
			return output.toByteArray();
		} catch (Exception exception) {
			throw new IllegalStateException("Could not generate the PDF", exception);
		}
	}
}
