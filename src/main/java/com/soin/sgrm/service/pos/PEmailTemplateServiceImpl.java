package com.soin.sgrm.service.pos;

import org.apache.commons.lang3.ArrayUtils;
import org.hibernate.criterion.Criterion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.PreencodedMimeBodyPart;

import com.soin.sgrm.configuration.GmailConfig;
import com.soin.sgrm.dao.pos.PEmailTemplateDao;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.Ambient;
import com.soin.sgrm.model.Dependency;
import com.soin.sgrm.model.EmailTemplate;
import com.soin.sgrm.model.Impact;
import com.soin.sgrm.model.Priority;
import com.soin.sgrm.model.Release;
import com.soin.sgrm.model.ReleaseObject;
import com.soin.sgrm.model.Release_Objects;
import com.soin.sgrm.model.Request;
import com.soin.sgrm.model.Risk;
import com.soin.sgrm.model.pos.PAmbient;
import com.soin.sgrm.model.pos.PAttentionGroup;
import com.soin.sgrm.model.pos.PDependency;
import com.soin.sgrm.model.pos.PEmailIncidence;
import com.soin.sgrm.model.pos.PEmailTemplate;
import com.soin.sgrm.model.pos.PImpact;
import com.soin.sgrm.model.pos.PIncidence;
import com.soin.sgrm.model.pos.PModuleRFC;
import com.soin.sgrm.model.pos.PModuleRelease;
import com.soin.sgrm.model.pos.PPriority;
import com.soin.sgrm.model.pos.PRFC;
import com.soin.sgrm.model.pos.PRelease;
import com.soin.sgrm.model.pos.PReleaseEditWithOutObjects;
import com.soin.sgrm.model.pos.PReleaseObject;
import com.soin.sgrm.model.pos.PRelease_Objects;
import com.soin.sgrm.model.pos.PRelease_RFCFast;
import com.soin.sgrm.model.pos.PRequest;
import com.soin.sgrm.model.pos.PRequestBaseR1;
import com.soin.sgrm.model.pos.PRequestRM_P1_R1;
import com.soin.sgrm.model.pos.PRequestRM_P1_R2;
import com.soin.sgrm.model.pos.PRequestRM_P1_R3;
import com.soin.sgrm.model.pos.PRequestRM_P1_R4;
import com.soin.sgrm.model.pos.PRequestRM_P1_R5;
import com.soin.sgrm.model.pos.PRisk;
import com.soin.sgrm.model.pos.PSiges;
import com.soin.sgrm.model.pos.PUser;
import com.soin.sgrm.model.pos.PUserInfo;
import com.soin.sgrm.model.pos.wf.PWFIncidence;
import com.soin.sgrm.model.pos.wf.PWFRFC;
import com.soin.sgrm.model.pos.wf.PWFRelease;
import com.soin.sgrm.model.pos.wf.PWFUser;

import com.soin.sgrm.response.JsonSheet;

import com.soin.sgrm.security.UserLogin;
import com.soin.sgrm.service.RequestService;
import com.soin.sgrm.service.SigesService;
import com.soin.sgrm.utils.CommonUtils;
import com.soin.sgrm.utils.Constant;
import com.soin.sgrm.utils.EnviromentConfig;

//import com.google.auth.oauth2.UserCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Transactional("transactionManagerPos")
@Service("PEmailTemplateService")
public class PEmailTemplateServiceImpl implements PEmailTemplateService {

	private static final Pattern imgRegExp = Pattern.compile("<img[^>]+src\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>");

	@Autowired
	PEmailTemplateDao dao;

	@Autowired
	PRequestRM_P1_R1Service requestServiceR1;

	@Autowired
	PRequestRM_P1_R2Service requestServiceR2;
	@Autowired
	PRequestRM_P1_R3Service requestServiceR3;

	@Autowired
	PRequestRM_P1_R4Service requestServiceR4;

	@Autowired
	PRequestRM_P1_R5Service requestServiceR5;
	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	SigesService sigeService;

	@Autowired
	PRequestService prequestService;

	@Autowired
	PSigesService psigeService;

	@Autowired

	PEmailIncidenceService pemailIncidenceService;

	@Autowired
	RequestService requestService;

	@Autowired
	PReleaseObjectService preleaseObjectService;

	@Autowired
	PRiskService priskService;

	@Autowired
	PImpactService pimpactService;

	@Autowired
	PPriorityService ppriorityService;

	@Autowired
	PUserInfoService pUserInfoService;
  @Autowired 
	private PModuleReleaseService pModuleReleaseService;
	@Autowired
	private PModuleRFCService pModuleRFCService;
	EnviromentConfig envConfig = new EnviromentConfig();

	@Override
	public List<PEmailTemplate> listAll() {
		return dao.listAll();
	}

	@Override
	public PEmailTemplate findById(Integer id) {
		return dao.findById(id);
	}

	@Override
	public void sendMail(String to, String cc, String subject, String html) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		try {
			Map<String, String> inlineImage = new HashMap<>();
			String body = html;
			body = Constant.getCharacterEmail(body);
			final Matcher matcher = imgRegExp.matcher(body);
			int i = 0;
			while (matcher.find()) {
				String src = matcher.group();
				if (body.indexOf(src) != -1) {
					String srcToken = "src=\"";
					int x = src.indexOf(srcToken);
					int y = src.indexOf("\"", x + srcToken.length());
					String srcText = src.substring(x + srcToken.length(), y);
					String cid = "image" + i;
					String newSrc = src.replace(srcText, "cid:" + cid);
					inlineImage.put(cid, srcText.split(",")[1]);
					body = body.replace(src, newSrc);
					i++;
				}
			}
			mimeMessage.setSubject(subject);
			mimeMessage.setSender(new InternetAddress("releaseice@soin.co.cr"));
			mimeMessage.setFrom(new InternetAddress("releaseice@soin.co.cr"));

			BodyPart bp = new MimeBodyPart();
			bp.setContent(body, "text/html");

			MimeMultipart mmp = new MimeMultipart();
			mmp.addBodyPart(bp);

			Iterator<Map.Entry<String, String>> it = inlineImage.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<String, String> pairs = it.next();
				PreencodedMimeBodyPart pmp = new PreencodedMimeBodyPart("base64");
				pmp.setHeader("Content-ID", "<" + pairs.getKey() + ">");
				pmp.setDisposition(MimeBodyPart.INLINE);
				pmp.setContent(pairs.getValue(), "image/png");
				mmp.addBodyPart(pmp);
			}

			mimeMessage.setContent(mmp, "UTF-8");

			for (String toUser : to.split(",")) {
				mimeMessage.addRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(toUser));
			}

			if (cc != null && !cc.trim().isEmpty()) {
				for (String ccUser : cc.split(",")) {
					mimeMessage.addRecipient(javax.mail.Message.RecipientType.CC, new InternetAddress(ccUser));
				}
			}

			// Enviar correo utilizando el servicio Gmail API (OAuth)
			sendEmailUsingOAuth(mimeMessage);
		} catch (Exception e) {
			Sentry.capture(e, "email");
			throw e;
		}
	}

	private void sendEmailUsingOAuth(MimeMessage mimeMessage) throws Exception {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		mimeMessage.writeTo(buffer);
		byte[] bytes = buffer.toByteArray();
		String encodedEmail = Base64.getUrlEncoder().encodeToString(bytes);
		// Instead of importing both, use the full package name when referring to the
		// class
		com.google.api.services.gmail.model.Message message = new com.google.api.services.gmail.model.Message();
		message.setRaw(encodedEmail);
		GmailConfig gmailConfig = new GmailConfig();
		// Enviar correo usando la API de Gmail con las credenciales OAuth
		gmailConfig.gmailService().users().messages().send("me", message).execute();
	}
	/*
	 * public void sendMail(String to, String cc, String subject, String html)
	 * throws Exception { MimeMessage mimeMessage = mailSender.createMimeMessage();
	 * mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8"); try {
	 * Map<String, String> inlineImage = new HashMap<String, String>(); String body
	 * = html; body = Constant.getCharacterEmail(body); final Matcher matcher =
	 * imgRegExp.matcher(body); int i = 0; while (matcher.find()) { String src =
	 * matcher.group(); if (body.indexOf(src) != -1) { String srcToken = "src=\"";
	 * int x = src.indexOf(srcToken); int y = src.indexOf("\"", x +
	 * srcToken.length()); String srcText = src.substring(x + srcToken.length(), y);
	 * String cid = "image" + i; String newSrc = src.replace(srcText, "cid:" + cid);
	 * inlineImage.put(cid, srcText.split(",")[1]); body = body.replace(src,
	 * newSrc); i++; } } mimeMessage.setSubject(subject); mimeMessage.setSender(new
	 * InternetAddress(envConfig.getEntry("mailUser"))); mimeMessage.setFrom(new
	 * InternetAddress(envConfig.getEntry("mailUser"))); BodyPart bp = new
	 * MimeBodyPart(); bp.setContent(body, "text/html"); MimeMultipart mmp = new
	 * MimeMultipart(); mmp.addBodyPart(bp); Iterator<Entry<String, String>> it =
	 * inlineImage.entrySet().iterator(); while (it.hasNext()) { Entry<String,
	 * String> pairs = it.next(); PreencodedMimeBodyPart pmp = new
	 * PreencodedMimeBodyPart("base64"); pmp.setHeader("Content-ID", "<" +
	 * pairs.getKey() + ">"); pmp.setDisposition(MimeBodyPart.INLINE);
	 * pmp.setContent(pairs.getValue(), "image/png"); mmp.addBodyPart(pmp); }
	 * mimeMessage.setContent(mmp, "UTF-8"); for (String toUser : to.split(",")) {
	 * mimeMessage.addRecipient(Message.RecipientType.TO, new
	 * InternetAddress(toUser)); } if (!((cc != null) ? cc : "").trim().equals(""))
	 * { for (String ccUser : cc.split(",")) {
	 * mimeMessage.addRecipient(Message.RecipientType.CC, new
	 * InternetAddress(ccUser)); } }
	 * 
	 * sendEmailUsingOAuth(mimeMessage); } catch (Exception e) { Sentry.capture(e,
	 * "email"); throw e; } }
	 */

	@Override
	public void updateEmail(PEmailTemplate email) {
		dao.updateEmail(email);
	}

	@Override
	public void saveEmail(PEmailTemplate email) {
		dao.saveEmail(email);
	}

	@Override
	public void sendMail(PRelease release, PEmailTemplate email) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		email = fillEmail(email, release);
		String body = email.getHtml();
		body = Constant.getCharacterEmail(body);
		MimeMultipart mmp = MimeMultipart(body);
		mimeMessage.setContent(mmp);
		mimeMessage.setSubject(email.getSubject());
		mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
		mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
		for (String toUser : email.getTo().split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
		}
		String ccFinish = "";
		String cc = "";
		if (!((email.getCc() != null) ? email.getCc() : "").trim().equals("")) {
			cc = email.getCc();
			if (release.getSenders() == null) {

				ccFinish = email.getCc();
				String[] split3 = ccFinish.split(",");
				boolean verify = ArrayUtils.contains(split3, release.getUser().getEmail());
				if (!verify) {
					ccFinish = cc + "," + release.getUser().getEmail();
				}
			} else {
				if (release.getSenders().trim().equals("")) {
					ccFinish = email.getCc();
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, release.getUser().getEmail());
					if (!verify) {
						ccFinish = cc + "," + release.getUser().getEmail();
					}
				} else {

					String[] split = release.getSenders().split(",");
					String[] splitCC = cc.split(",");
					ccFinish = release.getSenders();
					for (int x = 0; splitCC.length > x; x++) {
						boolean verify = ArrayUtils.contains(split, splitCC[x]);
						if (!verify) {
							ccFinish = ccFinish + "," + splitCC[x];
						}
					}
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, release.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + release.getUser().getEmail();
					}
				}

			}
		} else {

			if (release.getSenders() == null) {
				ccFinish = release.getUser().getEmail();
			} else {
				if (release.getSenders().trim().equals("")) {
					ccFinish = release.getUser().getEmail();
				} else {
					String[] split = release.getSenders().split(",");
					ccFinish = release.getSenders();
					boolean verify = ArrayUtils.contains(split, release.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + release.getUser().getEmail();
					}

				}
			}
		}

		String[] split = ccFinish.split(",");
		String[] splitTo = email.getTo().split(",");
		String ccUserFinal = "";
		for (String ccFinal : split) {

			boolean verify = ArrayUtils.contains(splitTo, ccFinal);
			if (!verify) {
				if (ccUserFinal.equals("")) {
					ccUserFinal = ccFinal;
				} else {
					ccUserFinal = ccUserFinal + "," + ccFinal;
				}
			}

		}
		for (String ccUser : ccUserFinal.split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
		}
		sendEmailUsingOAuth(mimeMessage);
	}

	public PEmailTemplate fillEmail(PEmailTemplate email, PRelease release) {
		String temp = "";
		String releaseNumber = release.getReleaseNumber();
		String[] parts = releaseNumber.split("\\.");
		boolean test = releaseNumber.contains(".");
		String tpo = "";
		for (String part : parts) {
			if (part.contains("TPO")) {
				String[] partsTPO = part.split("TPO");
				String[] partsNumber = part.split(partsTPO[1]);
				tpo = partsNumber[0] + "-" + partsTPO[1];
			}
		}

		PRequest request = new PRequest();
		if (tpo != "") {
			request = prequestService.findByNameCode(tpo);
		}

		/* ------ body ------ */
		if (email.getHtml().contains("{{userName}}")) {
			email.setHtml(email.getHtml().replace("{{userName}}",
					(release.getUser().getFullName() != null ? release.getUser().getFullName() : "")));
		}

		if (email.getHtml().contains("{{releaseNumber}}")) {
			email.setHtml(email.getHtml().replace("{{releaseNumber}}",
					(release.getReleaseNumber() != null ? release.getReleaseNumber() : "")));
		}

		if (email.getHtml().contains("{{description}}")) {
			String description = release.getDescription() != null ? release.getDescription() : "";
			description = description.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{description}}", description));
		}

		if (email.getHtml().contains("{{observation}}")) {
			String observation = release.getObservations() != null ? release.getObservations() : "";
			observation = observation.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{observation}}", observation));
		}

		if (email.getHtml().contains("{{functionalSolution}}")) {
			String functionalSolution = release.getFunctionalSolution() != null ? release.getFunctionalSolution() : "";
			functionalSolution = functionalSolution.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{functionalSolution}}", functionalSolution));
		}

		if (email.getHtml().contains("{{minimalEvidence}}")) {
			String minimalEvidence = release.getMinimal_evidence() != null ? release.getMinimal_evidence() : "";
			minimalEvidence = minimalEvidence.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{minimalEvidence}}", minimalEvidence));
		}
		if (email.getHtml().contains("{{priority}}")) {
			email.setHtml(email.getHtml().replace("{{priority}}",
					(release.getPriority().getName() != null ? release.getPriority().getName() : "")));
		}
		if (email.getHtml().contains("{{message}}")) {
			email.setHtml(email.getHtml().replace("{{message}}",
					(release.getMessage() != null ? release.getMessage() : "NA")));
		}

		if (email.getHtml().contains("{{tpoNumber}}")) {
			email.setHtml(email.getHtml().replace("{{tpoNumber}}", (tpo != null ? tpo : "NA")));
		}

		if (email.getHtml().contains("{{tpoDescription}}")) {
			email.setHtml(email.getHtml().replace("{{tpoDescription}}",
					(request.getDescription() != null ? request.getDescription() : "NA")));
		}

		if (email.getHtml().contains("{{technicalSolution}}")) {
			String technicalSolution = release.getTechnicalSolution() != null ? release.getTechnicalSolution() : "";
			technicalSolution = technicalSolution.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{technicalSolution}}", technicalSolution));
		}

		if (email.getHtml().contains("{{ambient}}")) {
			temp = "";
			for (PAmbient amb : release.getAmbients()) {
				temp += amb.getName() + "<br>";
			}
			email.setHtml(email.getHtml().replace("{{ambient}}", (temp.equals("") ? "Sin ambientes definidos" : temp)));
		}

		if (email.getHtml().contains("{{dependencies}}")) {
			temp = "";
			int i = 1;
			for (PDependency dep : release.getDependencies()) {
				temp += i + ": " + dep.getTo_release().getReleaseNumber() + "<br>";
				i++;
			}
			email.setHtml(email.getHtml().replace("{{dependencies}}",
					(temp.equals("") ? "Sin dependencias definidos" : temp)));
		}
		List<PModuleRelease> verification = pModuleReleaseService.findByIdRelease(release.getId());
		if (email.getHtml().contains("{{modules}}")) {
			temp = "<ul>";

			for (PModuleRelease obj : verification) {
				temp += "<li> Módulo:" + obj.getModule().getName() + "</li>";
				temp += "<li> Proceso:" + obj.getProcess().getName() + "</li>";
			}
			temp += "</ul>";
			email.setHtml(email.getHtml().replace("{{modules}}", (temp.equals("") ? "Sin modulos definidos" : temp)));
		}
		if (email.getHtml().contains("{{objects}}")) {
			temp = "<ul>";

			for (PReleaseObject obj : release.getObjects()) {
				temp += "<li> " + obj.getName() + "</li>";
			}
			temp += "</ul>";
			email.setHtml(email.getHtml().replace("{{objects}}", (temp.equals("") ? "Sin objetos definidos" : temp)));
		}

		if (email.getHtml().contains("{{version}}")) {
			email.setHtml(email.getHtml().replace("{{version}}",
					(release.getVersionNumber() != null ? release.getVersionNumber() : "")));
		}

		/* ------ Subject ------ */
		if (email.getSubject().contains("{{tpoNumber}}")) {
			email.setSubject(email.getSubject().replace("{{tpoNumber}}", (tpo != "" ? tpo : "")));
		}
		if (email.getSubject().contains("{{releaseNumber}}")) {
			email.setSubject(email.getSubject().replace("{{releaseNumber}}",
					(release.getReleaseNumber() != null ? release.getReleaseNumber() : "")));
		}
		if (email.getSubject().contains("{{version}}")) {
			email.setSubject(email.getSubject().replace("{{version}}",
					(release.getVersionNumber() != null ? release.getVersionNumber() : "")));
		}
		if (email.getSubject().contains("{{priority}}")) {
			email.setSubject(email.getSubject().replace("{{priority}}",
					(release.getPriority().getName() != null ? release.getPriority().getName() : "")));
		}

		if (email.getSubject().contains("{{impact}}")) {
			email.setSubject(email.getSubject().replace("{{impact}}",
					(release.getImpact().getName() != null ? release.getImpact().getName() : "")));
		}

		if (email.getSubject().contains("{{risk}}")) {
			email.setSubject(email.getSubject().replace("{{risk}}",
					(release.getRisk().getName() != null ? release.getRisk().getName() : "")));
		}

		return email;
	}

	@SuppressWarnings("unused")
	private MimeMultipart MimeMultipart(String body) throws MessagingException {
		MimeMultipart mmp = new MimeMultipart();
		Map<String, String> inlineImage = new HashMap<String, String>();
		final Matcher matcher = imgRegExp.matcher(body);
		int i = 0;
		while (matcher.find()) {
			String src = matcher.group();
			if (body.indexOf(src) != -1) {
				String srcToken = "src=\"";
				int x = src.indexOf(srcToken);
				int y = src.indexOf("\"", x + srcToken.length());
				String srcText = src.substring(x + srcToken.length(), y);
				String cid = "image" + i;
				String newSrc = src.replace(srcText, "cid:" + cid);
				inlineImage.put(cid, srcText.split(",")[1]);
				body = body.replace(src, newSrc);
				i++;
			}
		}
		BodyPart bp = new MimeBodyPart();
		bp.setContent(body, "text/html");
		mmp.addBodyPart(bp);
		Iterator<Entry<String, String>> it = inlineImage.entrySet().iterator();
		while (it.hasNext()) {
			Entry<String, String> pairs = it.next();
			PreencodedMimeBodyPart pmp = new PreencodedMimeBodyPart("base64");
			pmp.setHeader("Content-ID", "<" + pairs.getKey() + ">");
			pmp.setDisposition(MimeBodyPart.INLINE);
			pmp.setContent(pairs.getValue(), "image/png");
			mmp.addBodyPart(pmp);
		}
		return mmp;
	}

	public PEmailTemplate fillEmail(PEmailTemplate email, PReleaseEditWithOutObjects release) {
		String temp = "";
		String releaseNumber = release.getReleaseNumber();
		String[] parts = releaseNumber.split("\\.");
		boolean test = releaseNumber.contains(".");
		String tpo = "";
		for (String part : parts) {
			if (part.contains("TPO")) {
				String[] partsTPO = part.split("TPO");
				String[] partsNumber = part.split(partsTPO[1]);
				tpo = partsNumber[0] + "-" + partsTPO[1];
			}
		}

		PRequest request = new PRequest();
		if (tpo != "") {
			request = prequestService.findByNameCode(tpo);
		}

		/* ------ body ------ */
		if (email.getHtml().contains("{{userName}}")) {
			email.setHtml(email.getHtml().replace("{{userName}}",
					(release.getUser().getFullName() != null ? release.getUser().getFullName() : "")));
		}

		if (email.getHtml().contains("{{releaseNumber}}")) {
			email.setHtml(email.getHtml().replace("{{releaseNumber}}",
					(release.getReleaseNumber() != null ? release.getReleaseNumber() : "")));
		}

		if (email.getHtml().contains("{{description}}")) {
			String description = release.getDescription() != null ? release.getDescription() : "";
			description = description.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{description}}", description));
		}

		if (email.getHtml().contains("{{observation}}")) {
			String observation = release.getObservations() != null ? release.getObservations() : "";
			observation = observation.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{observation}}", observation));
		}

		if (email.getHtml().contains("{{functionalSolution}}")) {
			String functionalSolution = release.getFunctionalSolution() != null ? release.getFunctionalSolution() : "";
			functionalSolution = functionalSolution.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{functionalSolution}}", functionalSolution));
		}

		if (email.getHtml().contains("{{minimalEvidence}}")) {
			String minimalEvidence = release.getMinimal_evidence() != null ? release.getMinimal_evidence() : "";
			minimalEvidence = minimalEvidence.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{minimalEvidence}}", minimalEvidence));
		}

		PPriority priority = ppriorityService.findById(release.getPriority());
		PImpact impact = pimpactService.findById(release.getImpact());
		PRisk risk = priskService.findById(release.getRisk());
		List<PRelease_Objects> listObjects = preleaseObjectService.listObjects(release.getId());

		if (email.getHtml().contains("{{priority}}")) {
			email.setHtml(
					email.getHtml().replace("{{priority}}", (priority.getName() != null ? priority.getName() : "")));
		}
		if (email.getHtml().contains("{{message}}")) {
			email.setHtml(email.getHtml().replace("{{message}}",
					(release.getMessage() != null ? release.getMessage() : "NA")));
		}

		if (email.getHtml().contains("{{tpoNumber}}")) {
			email.setHtml(email.getHtml().replace("{{tpoNumber}}", (tpo != null ? tpo : "NA")));
		}

		if (email.getHtml().contains("{{tpoDescription}}")) {
			email.setHtml(email.getHtml().replace("{{tpoDescription}}",
					(request.getDescription() != null ? request.getDescription() : "NA")));
		}

		if (email.getHtml().contains("{{technicalSolution}}")) {
			String technicalSolution = release.getTechnicalSolution() != null ? release.getTechnicalSolution() : "";
			technicalSolution = technicalSolution.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{technicalSolution}}", technicalSolution));
		}

		if (email.getHtml().contains("{{ambient}}")) {
			temp = "";
			for (PAmbient amb : release.getAmbients()) {
				temp += amb.getName() + "<br>";
			}
			email.setHtml(email.getHtml().replace("{{ambient}}", (temp.equals("") ? "Sin ambientes definidos" : temp)));
		}

		if (email.getHtml().contains("{{dependencies}}")) {
			temp = "";
			int i = 1;
			for (PDependency dep : release.getDependencies()) {
				temp += i + ": " + dep.getTo_release().getReleaseNumber() + "<br>";
				i++;
			}
			email.setHtml(email.getHtml().replace("{{dependencies}}",
					(temp.equals("") ? "Sin dependencias definidos" : temp)));
		}
		List<PModuleRelease> verification = pModuleReleaseService.findByIdRelease(release.getId());
		if (email.getHtml().contains("{{modules}}")) {
			temp = "<ul>";

			for (PModuleRelease obj : verification) {
				temp += "<li> Módulo:" + obj.getModule().getName() + "</li>";
				temp += "<li> Proceso:" + obj.getProcess().getName() + "</li>";
			}
			temp += "</ul>";
			email.setHtml(email.getHtml().replace("{{modules}}", (temp.equals("") ? "Sin modulos definidos" : temp)));
		}
		if (email.getHtml().contains("{{objects}}")) {
			temp = "<ul>";

			for (PRelease_Objects obj : listObjects) {
				temp += "<li> " + obj.getObjects().getName() + "</li>";
			}
			temp += "</ul>";
			email.setHtml(email.getHtml().replace("{{objects}}", (temp.equals("") ? "Sin objetos definidos" : temp)));
		}

		if (email.getHtml().contains("{{version}}")) {
			email.setHtml(email.getHtml().replace("{{version}}",
					(release.getVersionNumber() != null ? release.getVersionNumber() : "")));
		}

		/* ------ Subject ------ */
		if (email.getSubject().contains("{{tpoNumber}}")) {
			email.setSubject(email.getSubject().replace("{{tpoNumber}}", (tpo != "" ? tpo : "")));
		}
		if (email.getSubject().contains("{{releaseNumber}}")) {
			email.setSubject(email.getSubject().replace("{{releaseNumber}}",
					(release.getReleaseNumber() != null ? release.getReleaseNumber() : "")));
		}
		if (email.getSubject().contains("{{version}}")) {
			email.setSubject(email.getSubject().replace("{{version}}",
					(release.getVersionNumber() != null ? release.getVersionNumber() : "")));
		}
		if (email.getSubject().contains("{{priority}}")) {
			email.setSubject(
					email.getSubject().replace("{{priority}}", (priority.getName() != null ? priority.getName() : "")));
		}

		if (email.getSubject().contains("{{impact}}")) {
			email.setSubject(
					email.getSubject().replace("{{impact}}", (impact.getName() != null ? impact.getName() : "")));
		}

		if (email.getSubject().contains("{{risk}}")) {
			email.setSubject(email.getSubject().replace("{{risk}}", (risk.getName() != null ? risk.getName() : "")));
		}

		return email;
	}

	@Override
	public boolean existEmailTemplate(String name) {
		return dao.existEmailTemplate(name);
	}

	@Override
	public boolean existEmailTemplate(String name, Integer id) {
		return dao.existEmailTemplate(name, id);
	}

	@Override
	public void deleteEmail(Integer id) {
		dao.deleteEmail(id);
	}

	@Override
	public void sendMail(PUserInfo user, String password, PEmailTemplate email) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		try {
			Map<String, String> inlineImage = new HashMap<String, String>();
			String body = email.getHtml();
			body = body.replace("{{date}}", new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
			body = body.replace("{{username}}", user.getUsername());
			body = body.replace("{{password}}", password);
			body = Constant.getCharacterEmail(body);
			final Matcher matcher = imgRegExp.matcher(body);
			int i = 0;
			while (matcher.find()) {
				String src = matcher.group();
				if (body.indexOf(src) != -1) {
					String srcToken = "src=\"";
					int x = src.indexOf(srcToken);
					int y = src.indexOf("\"", x + srcToken.length());
					String srcText = src.substring(x + srcToken.length(), y);
					String cid = "image" + i;
					String newSrc = src.replace(srcText, "cid:" + cid);
					inlineImage.put(cid, srcText.split(",")[1]);
					body = body.replace(src, newSrc);
					i++;
				}
			}
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			BodyPart bp = new MimeBodyPart();
			bp.setContent(body, "text/html");
			MimeMultipart mmp = new MimeMultipart();
			mmp.addBodyPart(bp);
			Iterator<Entry<String, String>> it = inlineImage.entrySet().iterator();
			while (it.hasNext()) {
				Entry<String, String> pairs = it.next();
				PreencodedMimeBodyPart pmp = new PreencodedMimeBodyPart("base64");
				pmp.setHeader("Content-ID", "<" + pairs.getKey() + ">");
				pmp.setDisposition(MimeBodyPart.INLINE);
				pmp.setContent(pairs.getValue(), "image/png");
				mmp.addBodyPart(pmp);
			}
			mimeMessage.setContent(mmp);
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(user.getEmailAddress()));
			sendEmailUsingOAuth(mimeMessage);
		} catch (Exception e) {
			Sentry.capture(e, "email");
			throw e;
		}
	}

	@Override
	public void sendMail(PWFRelease releaseEmail, PEmailTemplate email, String motive) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(releaseEmail.getSystem() != null ? releaseEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(releaseEmail.getStatus() != null ? releaseEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(releaseEmail.getUser().getFullName() != null ? releaseEmail.getUser().getFullName() : "")));
			}
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}",
						(releaseEmail.getOperator() != null ? releaseEmail.getOperator() : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(releaseEmail.getCreateDate());
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : releaseEmail.getNode().getUsers()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			// Se notifica el usuario que lo solicito
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(releaseEmail.getUser().getEmail()));

			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void sendMailActor(PWFRelease releaseEmail, PEmailTemplate email) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(releaseEmail.getSystem() != null ? releaseEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(releaseEmail.getStatus() != null ? releaseEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(releaseEmail.getUser().getFullName() != null ? releaseEmail.getUser().getFullName() : "")));
			}
			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : releaseEmail.getNode().getActors()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailNotify(PWFRelease releaseEmail, PEmailTemplate email, String user) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(releaseEmail.getSystem() != null ? releaseEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(releaseEmail.getReleaseNumber() != null ? releaseEmail.getReleaseNumber() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(releaseEmail.getStatus() != null ? releaseEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(releaseEmail.getUser().getFullName() != null ? releaseEmail.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}", (user != null ? user : "")));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (releaseEmail.getMotive() != null ? user : "N/M")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(releaseEmail.getCreateDate());
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			String temp;
			if (email.getHtml().contains("{{actors}}")) {
				temp = "<ul>";

				for (PWFUser obj : releaseEmail.getNode().getActors()) {
					temp += "<li><b> " + obj.getFullName() + "</b></li>";
				}
				temp += "</ul>";
				email.setHtml(
						email.getHtml().replace("{{actors}}", (temp.equals("") ? "Sin actores definidos" : temp)));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : releaseEmail.getNode().getUsers()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailRFC(PRFC rfc, PEmailTemplate email) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		email = fillEmail(email, rfc);
		String body = email.getHtml();
		body = Constant.getCharacterEmail(body);
		MimeMultipart mmp = MimeMultipart(body);
		mimeMessage.setContent(mmp);
		mimeMessage.setSubject(email.getSubject());
		mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
		mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
		for (String toUser : email.getTo().split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
		}
		String ccFinish = "";
		String cc = "";
		if (!((email.getCc() != null) ? email.getCc() : "").trim().equals("")) {
			cc = email.getCc();
			if (rfc.getSenders() == null) {

				ccFinish = email.getCc();
				String[] split3 = ccFinish.split(",");
				boolean verify = ArrayUtils.contains(split3, rfc.getUser().getEmail());
				if (!verify) {
					ccFinish = cc + "," + rfc.getUser().getEmail();
				}
			} else {
				if (rfc.getSenders().trim().equals("")) {
					ccFinish = email.getCc();
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, rfc.getUser().getEmail());
					if (!verify) {
						ccFinish = cc + "," + rfc.getUser().getEmail();
					}
				} else {

					String[] split = rfc.getSenders().split(",");
					String[] splitCC = cc.split(",");
					ccFinish = rfc.getSenders();
					for (int x = 0; splitCC.length > x; x++) {
						boolean verify = ArrayUtils.contains(split, splitCC[x]);
						if (!verify) {
							ccFinish = ccFinish + "," + splitCC[x];
						}
					}
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, rfc.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + rfc.getUser().getEmail();
					}
				}

			}
		} else {

			if (rfc.getSenders() == null) {
				ccFinish = rfc.getUser().getEmail();
			} else {
				if (rfc.getSenders().trim().equals("")) {
					ccFinish = rfc.getUser().getEmail();
				} else {
					String[] split = rfc.getSenders().split(",");
					ccFinish = rfc.getSenders();
					boolean verify = ArrayUtils.contains(split, rfc.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + rfc.getUser().getEmail();
					}

				}
			}
		}

		String[] split = ccFinish.split(",");
		String[] splitTo = email.getTo().split(",");
		String ccUserFinal = "";
		for (String ccFinal : split) {

			boolean verify = ArrayUtils.contains(splitTo, ccFinal);
			if (!verify) {
				if (ccUserFinal.equals("")) {
					ccUserFinal = ccFinal;
				} else {
					ccUserFinal = ccUserFinal + "," + ccFinal;
				}
			}

		}
		for (String ccUser : ccUserFinal.split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
		}

		sendEmailUsingOAuth(mimeMessage);
	}

	public PEmailTemplate fillEmail(PEmailTemplate email, PRFC rfc) {
		String temp = "";
		/* ------ body ------ */
		if (email.getHtml().contains("{{userName}}")) {
			email.setHtml(email.getHtml().replace("{{userName}}",
					(rfc.getUser().getFullName() != null ? rfc.getUser().getFullName() : "")));
		}

		if (email.getHtml().contains("{{rfcNumber}}")) {
			email.setHtml(
					email.getHtml().replace("{{rfcNumber}}", (rfc.getNumRequest() != null ? rfc.getNumRequest() : "")));
		}

		if (email.getHtml().contains("{{detail}}")) {
			String detail = rfc.getDetail() != null ? rfc.getDetail() : "";
			detail = detail.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{detail}}", detail));
		}

		if (email.getHtml().contains("{{reason}}")) {
			String reason = rfc.getReasonChange() != null ? rfc.getReasonChange() : "";
			reason = reason.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{reason}}", reason));
		}

		if (email.getHtml().contains("{{requestDateBegin}}")) {
			String requestDateBegin = rfc.getRequestDateBegin() != null ? rfc.getRequestDateBegin() : "";
			requestDateBegin = requestDateBegin.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{requestDateBegin}}", requestDateBegin));
		}

		if (email.getHtml().contains("{{requestDateFinish}}")) {
			String requestDateFinish = rfc.getRequestDateFinish() != null ? rfc.getRequestDateFinish() : "";
			requestDateFinish = requestDateFinish.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{requestDateFinish}}", requestDateFinish));
		}

		if (email.getHtml().contains("{{effect}}")) {
			String effect = rfc.getEffect() != null ? rfc.getEffect() : "";
			effect = effect.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{effect}}", effect));
		}
		List<PModuleRFC> verification = pModuleRFCService.findByIdRFC(rfc.getId());
		if (email.getHtml().contains("{{modules}}")) {
			temp = "<ul>";

			for (PModuleRFC obj : verification) {
				temp += "<li> Módulo:" + obj.getModule().getName() + "</li>";
				temp += "<li> Proceso:" + obj.getProcess().getName() + "</li>";
			}
			temp += "</ul>";
			email.setHtml(email.getHtml().replace("{{modules}}", (temp.equals("") ? "Sin modulos definidos" : temp)));
		}
		if (email.getHtml().contains("{{releases}}")) {
			temp = "<table border=1>";
			temp += "<tr>" + "<th>Numero release</th>" + "<th>Detalle</th>" + "</tr>";
			for (PRelease_RFCFast release : rfc.getReleases()) {
				temp += "<tr>";

				temp += "<td>" + release.getReleaseNumber() + "</td>";
				temp += "<td>" + release.getDescription() + "</td>";
				temp += "</tr>";
			}

			temp += "</table>";
			email.setHtml(email.getHtml().replace("{{releases}}", (temp.equals("") ? "Sin releases definidos" : temp)));
		}

		if (email.getHtml().contains("{{priority}}")) {
			email.setHtml(email.getHtml().replace("{{priority}}",
					(rfc.getPriority().getName() != null ? rfc.getPriority().getName() : "")));
		}

		if (email.getHtml().contains("{{systemsInvolved}}")) {
			temp = "";
			PSiges codeSiges = psigeService.findByKey("codeSiges", rfc.getCodeProyect());

			List<String> systemsInvolved = new ArrayList<String>();

			systemsInvolved.add(codeSiges.getSystem().getName());
			String nameSystem = "";
			boolean validate = true;
			Set<PRelease_RFCFast> releases = rfc.getReleases();
			if (releases != null) {
				if (releases.size() != 0) {
					for (PRelease_RFCFast release : releases) {
						nameSystem = release.getSystem().getName();
						for (String system : systemsInvolved) {
							if (system.equals(nameSystem)) {
								validate = false;
							}
						}
						if (validate) {
							systemsInvolved.add(nameSystem);
						}
						validate = true;
					}
				}
			}
			for (String systems : systemsInvolved) {
				temp += systems + "<br>";
			}

			email.setHtml(email.getHtml().replace("{{systemsInvolved}}",
					(temp.equals("") ? "Sin sistemas definidos" : temp)));
		}

		/* ------ Subject ------ */
		if (email.getSubject().contains("{{rfcNumber}}")) {
			email.setSubject(email.getSubject().replace("{{rfcNumber}}",
					(rfc.getNumRequest() != null ? rfc.getNumRequest() : "")));
		}

		if (email.getSubject().contains("{{priority}}")) {
			email.setSubject(email.getSubject().replace("{{priority}}",
					(rfc.getPriority().getName() != null ? rfc.getPriority().getName() : "")));
		}

		if (email.getSubject().contains("{{impact}}")) {
			email.setSubject(email.getSubject().replace("{{impact}}",
					(rfc.getImpact().getName() != null ? rfc.getImpact().getName() : "")));
		}

		if (email.getSubject().contains("{{typeChange}}")) {
			email.setSubject(email.getSubject().replace("{{typeChange}}",
					(rfc.getTypeChange().getName() != null ? rfc.getTypeChange().getName() : "")));
		}

		if (email.getHtml().contains("{{message}}")) {
			email.setHtml(email.getHtml().replace("{{message}}", (rfc.getMessage() != null ? rfc.getMessage() : "NA")));
		}

		if (email.getSubject().contains("{{systemMain}}")) {
			temp = "";
			PSiges codeSiges = psigeService.findByKey("codeSiges", rfc.getCodeProyect());

			temp += codeSiges.getSystem().getName();

			email.setSubject(email.getSubject().replace("{{systemMain}}", (temp.equals("") ? "Sin sistema" : temp)));
		}

		return email;
	}

	@Override
	public PEmailTemplate getByKey(String key, String value) {
		return dao.getByKey(key, value);
	}

	@Override
	public PEmailTemplate getById(Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void save(PEmailTemplate model) {
		// TODO Auto-generated method stub

	}

	@Override
	public void merge(PEmailTemplate model) {
		// TODO Auto-generated method stub

	}

	@Override
	public void saveOrUpdate(PEmailTemplate model) {
		// TODO Auto-generated method stub

	}

	@Override
	public void update(PEmailTemplate model) {
		// TODO Auto-generated method stub

	}

	@Override
	public void flush() {
		// TODO Auto-generated method stub

	}

	@Override
	public void clear() {
		// TODO Auto-generated method stub

	}

	@Override
	public void deleteByKey(String key, String value) {
		// TODO Auto-generated method stub

	}

	@Override
	public void delete(PEmailTemplate model) {
		// TODO Auto-generated method stub

	}

	@Override
	public JsonSheet<PEmailTemplate> findAll(Integer sEcho, Integer iDisplayStart, Integer iDisplayLength,
			Map<String, Object> columns, Criterion qSrch) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public JsonSheet<PEmailTemplate> findAll(Integer sEcho, Integer iDisplayStart, Integer iDisplayLength,
			Map<String, Object> columns, Criterion qSrch, List<String> fetchs) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public JsonSheet<PEmailTemplate> findAll(Integer sEcho, Integer iDisplayStart, Integer iDisplayLength,
			Map<String, Object> columns, Criterion qSrch, List<String> fetchs, Map<String, String> alias,
			Integer veri) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<PEmailTemplate> findAll() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void sendMailRequestR4(PRequestBaseR1 requestEmail, PEmailTemplate email) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		email = fillEmail(email, requestEmail);
		String body = email.getHtml();
		body = Constant.getCharacterEmail(body);
		MimeMultipart mmp = MimeMultipart(body);
		mimeMessage.setContent(mmp);
		mimeMessage.setSubject(email.getSubject());
		mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
		mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
		for (String toUser : email.getTo().split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
		}
		String ccFinish = "";
		String cc = "";
		if (!((email.getCc() != null) ? email.getCc() : "").trim().equals("")) {
			cc = email.getCc();
			if (requestEmail.getSenders() == null) {

				ccFinish = email.getCc();
				String[] split3 = ccFinish.split(",");
				boolean verify = ArrayUtils.contains(split3, requestEmail.getUser().getEmail());
				if (!verify) {
					ccFinish = cc + "," + requestEmail.getUser().getEmail();
				}
			} else {
				if (requestEmail.getSenders().trim().equals("")) {
					ccFinish = email.getCc();
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, requestEmail.getUser().getEmail());
					if (!verify) {
						ccFinish = cc + "," + requestEmail.getUser().getEmail();
					}
				} else {

					String[] split = requestEmail.getSenders().split(",");
					String[] splitCC = cc.split(",");
					ccFinish = requestEmail.getSenders();
					for (int x = 0; splitCC.length > x; x++) {
						boolean verify = ArrayUtils.contains(split, splitCC[x]);
						if (!verify) {
							ccFinish = ccFinish + "," + splitCC[x];
						}
					}
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, requestEmail.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + requestEmail.getUser().getEmail();
					}
				}

			}
		} else {

			if (requestEmail.getSenders() == null) {
				ccFinish = requestEmail.getUser().getEmail();
			} else {
				if (requestEmail.getSenders().trim().equals("")) {
					ccFinish = requestEmail.getUser().getEmail();
				} else {
					String[] split = requestEmail.getSenders().split(",");
					ccFinish = requestEmail.getSenders();
					boolean verify = ArrayUtils.contains(split, requestEmail.getUser().getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + requestEmail.getUser().getEmail();
					}

				}
			}
		}

		String[] split = ccFinish.split(",");
		String[] splitTo = email.getTo().split(",");
		String ccUserFinal = "";
		for (String ccFinal : split) {

			boolean verify = ArrayUtils.contains(splitTo, ccFinal);
			if (!verify) {
				if (ccUserFinal.equals("")) {
					ccUserFinal = ccFinal;
				} else {
					ccUserFinal = ccUserFinal + "," + ccFinal;
				}
			}

		}
		for (String ccUser : ccUserFinal.split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
		}

		sendEmailUsingOAuth(mimeMessage);
	}

	public PEmailTemplate fillEmail(PEmailTemplate email, PRequestBaseR1 request) {
		String temp = "";

		if (request.getTypePetition().getCode().equals("RM-P1-R4")) {
			/* ------ body ------ */
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(request.getUser().getFullName() != null ? request.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{requestNumber}}")) {
				email.setHtml(email.getHtml().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{projectCode}}", projectCode));
			}

			if (email.getHtml().contains("{{requestDate}}")) {
				String requestDate = request.getRequestDate() != null ? request.getRequestDate().toString() : "";
				requestDate = requestDate.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{requestDate}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(request.getRequestDate().getTime())));
			}
			if (email.getHtml().contains("{{message}}")) {
				email.setHtml(email.getHtml().replace("{{message}}",
						(request.getMessage() != null ? request.getMessage() : "NA")));
			}

			if (email.getHtml().contains("{{users}}")) {
				temp = "<table border=1>";
				temp += "<tr>" + "<th>Nombre</th>" + "<th>Correo</th>" + "<th>Tipo</th>" + "<th>Permisos</th>"
						+ "<th>Ambiente</th>" + "<th>Espec</th>" + "</tr>";
				List<PRequestRM_P1_R4> users = requestServiceR4.listRequestRm4(request.getId());
				for (PRequestRM_P1_R4 user : users) {
					temp += "<tr>";

					temp += "<td>" + user.getName() + "</td>";
					temp += "<td>" + user.getEmail() + "</td>";
					temp += "<td>" + user.getType().getCode() + "</td>";
					temp += "<td>" + user.getPermissions() + "</td>";
					temp += "<td>" + user.getAmbient().getName() + "</td>";
					temp += "<td>" + user.getEspec() + "</td>";

					temp += "</tr>";
				}

				temp += "</table>";
				email.setHtml(
						email.getHtml().replace("{{users}}", (temp.equals("") ? "Sin usuarios definidos" : temp)));
			}

			/* ------ Subject ------ */
			if (email.getSubject().contains("{{requestNumber}}")) {
				email.setSubject(email.getSubject().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}
			if (email.getSubject().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setSubject(email.getSubject().replace("{{projectCode}}", projectCode));
			}

			if (email.getSubject().contains("{{systemMain}}")) {
				temp = "";
				PSiges codeSiges = psigeService.findByKey("codeSiges", request.getCodeProyect());

				temp += codeSiges.getSystem().getName();

				email.setSubject(
						email.getSubject().replace("{{systemMain}}", (temp.equals("") ? "Sin sistema" : temp)));
			}
			return email;
		} else if (request.getTypePetition().getCode().equals("RM-P1-R5")) {
			PRequestRM_P1_R5 requestRM5 = requestServiceR5.requestRm5(request.getId());
			/* ------ body ------ */
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(request.getUser().getFullName() != null ? request.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{requestNumber}}")) {
				email.setHtml(email.getHtml().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{projectCode}}", projectCode));
			}

			if (email.getHtml().contains("{{requestDate}}")) {
				String requestDate = request.getRequestDate() != null ? request.getRequestDate().toString() : "";
				requestDate = requestDate.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{requestDate}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(request.getRequestDate().getTime())));
			}
			if (email.getHtml().contains("{{message}}")) {
				email.setHtml(email.getHtml().replace("{{message}}",
						(request.getMessage() != null ? request.getMessage() : "NA")));
			}
			if (email.getHtml().contains("{{justify}}")) {
				email.setHtml(email.getHtml().replace("{{justify}}",
						(requestRM5.getJustify() != null ? requestRM5.getJustify() : "NA")));
			}
			if (email.getHtml().contains("{{changeService}}")) {
				email.setHtml(email.getHtml().replace("{{changeService}}",
						(requestRM5.getChangeService() != null ? requestRM5.getChangeService() : "NA")));
			}
			if (email.getHtml().contains("{{typeChange}}")) {
				email.setHtml(email.getHtml().replace("{{typeChange}}",
						(requestRM5.getTypeChange() != null ? requestRM5.getTypeChange() : "NA")));
			}
			if (email.getHtml().contains("{{ambient}}")) {
				email.setHtml(email.getHtml().replace("{{ambient}}",
						(requestRM5.getAmbient() != null ? requestRM5.getAmbient() : "NA")));
			}
			/* ------ Subject ------ */
			if (email.getSubject().contains("{{requestNumber}}")) {
				email.setSubject(email.getSubject().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getSubject().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setSubject(email.getSubject().replace("{{projectCode}}", projectCode));
			}

			if (email.getSubject().contains("{{systemMain}}")) {
				temp = "";
				PSiges codeSiges = psigeService.findByKey("codeSiges", request.getCodeProyect());

				temp += codeSiges.getSystem().getName();

				email.setSubject(
						email.getSubject().replace("{{systemMain}}", (temp.equals("") ? "Sin sistema" : temp)));
			}
		} else if (request.getTypePetition().getCode().equals("RM-P1-R2")) {
			PRequestRM_P1_R2 requestRM2 = requestServiceR2.requestRm2(request.getId());
			/* ------ body ------ */
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(request.getUser().getFullName() != null ? request.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{requestNumber}}")) {
				email.setHtml(email.getHtml().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{projectCode}}", projectCode));
			}

			if (email.getHtml().contains("{{requestDate}}")) {
				String requestDate = request.getRequestDate() != null ? request.getRequestDate().toString() : "";
				requestDate = requestDate.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{requestDate}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(request.getRequestDate().getTime())));
			}
			if (email.getHtml().contains("{{message}}")) {
				email.setHtml(email.getHtml().replace("{{message}}",
						(request.getMessage() != null ? request.getMessage() : "NA")));
			}
			if (email.getHtml().contains("{{hierarchy}}")) {
				email.setHtml(email.getHtml().replace("{{hierarchy}}",
						(requestRM2.getHierarchy() != null ? requestRM2.getHierarchy() : "NA")));
			}
			if (email.getHtml().contains("{{typeService}}")) {
				email.setHtml(email.getHtml().replace("{{typeService}}",
						(requestRM2.getTypeService() != null ? requestRM2.getTypeService() : "NA")));
			}
			if (email.getHtml().contains("{{requeriments}}")) {
				email.setHtml(email.getHtml().replace("{{requeriments}}",
						(requestRM2.getRequeriments() != null ? requestRM2.getRequeriments() : "NA")));
			}
			if (email.getHtml().contains("{{ambient}}")) {
				email.setHtml(email.getHtml().replace("{{ambient}}",
						(requestRM2.getAmbient() != null ? requestRM2.getAmbient() : "NA")));
			}
			/* ------ Subject ------ */
			if (email.getSubject().contains("{{requestNumber}}")) {
				email.setSubject(email.getSubject().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getSubject().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setSubject(email.getSubject().replace("{{projectCode}}", projectCode));
			}

			if (email.getSubject().contains("{{systemMain}}")) {
				temp = "";
				PSiges codeSiges = psigeService.findByKey("codeSiges", request.getCodeProyect());

				temp += codeSiges.getSystem().getName();

				email.setSubject(
						email.getSubject().replace("{{systemMain}}", (temp.equals("") ? "Sin sistema" : temp)));
			}
		} else if (request.getTypePetition().getCode().equals("RM-P1-R3")) {
			PRequestRM_P1_R3 requestRM3 = requestServiceR3.requestRm3(request.getId());
			/* ------ body ------ */
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(request.getUser().getFullName() != null ? request.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{requestNumber}}")) {
				email.setHtml(email.getHtml().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{projectCode}}", projectCode));
			}

			if (email.getHtml().contains("{{requestDate}}")) {
				String requestDate = request.getRequestDate() != null ? request.getRequestDate().toString() : "";
				requestDate = requestDate.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{requestDate}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(request.getRequestDate().getTime())));
			}
			if (email.getHtml().contains("{{message}}")) {
				email.setHtml(email.getHtml().replace("{{message}}",
						(request.getMessage() != null ? request.getMessage() : "NA")));
			}
			if (email.getHtml().contains("{{usersRm}}")) {
				email.setHtml(email.getHtml().replace("{{usersRm}}",
						(requestRM3.getListNames() != null ? requestRM3.getListNames() : "NA")));
			}
			if (email.getHtml().contains("{{method}}")) {
				email.setHtml(email.getHtml().replace("{{method}}",
						(requestRM3.getConnectionMethod() != null ? requestRM3.getConnectionMethod() : "NA")));
			}

			/* ------ Subject ------ */
			if (email.getSubject().contains("{{requestNumber}}")) {
				email.setSubject(email.getSubject().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getSubject().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setSubject(email.getSubject().replace("{{projectCode}}", projectCode));
			}
			if (email.getSubject().contains("{{systemMain}}")) {
				temp = "";
				PSiges codeSiges = psigeService.findByKey("codeSiges", request.getCodeProyect());

				temp += codeSiges.getSystem().getName();

				email.setSubject(
						email.getSubject().replace("{{systemMain}}", (temp.equals("") ? "Sin sistema" : temp)));
			}
		} else if (request.getTypePetition().getCode().equals("RM-P1-R1")) {
			PRequestRM_P1_R1 requestRM1 = requestServiceR1.requestRm1(request.getId());
			/* ------ body ------ */
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(request.getUser().getFullName() != null ? request.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{requestNumber}}")) {
				email.setHtml(email.getHtml().replace("{{requestNumber}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{projectCode}}", projectCode));
			}

			if (email.getHtml().contains("{{requestDate}}")) {
				String requestDate = request.getRequestDate() != null ? request.getRequestDate().toString() : "";
				requestDate = requestDate.replace("\n", "<br>");
				email.setHtml(email.getHtml().replace("{{requestDate}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(request.getRequestDate().getTime())));
			}
			if (email.getHtml().contains("{{message}}")) {
				email.setHtml(email.getHtml().replace("{{message}}",
						(request.getMessage() != null ? request.getMessage() : "NA")));
			}
			if (email.getHtml().contains("{{requeriments}}")) {
				email.setHtml(email.getHtml().replace("{{requeriments}}",
						(requestRM1.getInitialRequeriments() != null ? requestRM1.getInitialRequeriments() : "NA")));
			}
			if (email.getHtml().contains("{{timeAnswer}}")) {
				email.setHtml(email.getHtml().replace("{{timeAnswer}}",
						(requestRM1.getTimeAnswer() != null ? requestRM1.getTimeAnswer() : "NA")));
			}
			if (email.getHtml().contains("{{observations}}")) {
				email.setHtml(email.getHtml().replace("{{observations}}",
						(requestRM1.getObservations() != null ? requestRM1.getObservations() : "NA")));
			}

			/* ------ Subject ------ */
			if (email.getSubject().contains("{{codeOpor}}")) {
				email.setSubject(email.getSubject().replace("{{codeOpor}}",
						(request.getNumRequest() != null ? request.getNumRequest() : "")));
			}

			if (email.getSubject().contains("{{projectCode}}")) {
				String projectCode = request.getSystemInfo().getName() != null ? request.getSystemInfo().getName() : "";
				projectCode = projectCode.replace("\n", "<br>");
				email.setSubject(email.getSubject().replace("{{projectCode}}", projectCode));
			}

		}

		return email;
	}

	@Override
	public void sendMailActorRFC(PWFRFC rfcEmail, PEmailTemplate email) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(rfcEmail.getSystemInfo() != null ? rfcEmail.getSystemInfo().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(rfcEmail.getStatus() != null ? rfcEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(rfcEmail.getUser().getFullName() != null ? rfcEmail.getUser().getFullName() : "")));
			}
			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : rfcEmail.getNode().getActors()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void sendMailNotifyRFC(PWFRFC rfcEmail, PEmailTemplate email, String user) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(rfcEmail.getSystemInfo() != null ? rfcEmail.getSystemInfo().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(rfcEmail.getStatus() != null ? rfcEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(rfcEmail.getUser().getFullName() != null ? rfcEmail.getUser().getFullName() : "")));
			}

			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}", (user != null ? user : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(rfcEmail.getRequestDate());
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			String temp;
			if (email.getHtml().contains("{{actors}}")) {
				temp = "<ul>";

				for (PWFUser obj : rfcEmail.getNode().getActors()) {
					temp += "<li><b> " + obj.getFullName() + "</b></li>";
				}
				temp += "</ul>";
				email.setHtml(
						email.getHtml().replace("{{actors}}", (temp.equals("") ? "Sin actores definidos" : temp)));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : rfcEmail.getNode().getUsers()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailRFC(PWFRFC rfcEmail, PEmailTemplate email, String motive) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(rfcEmail.getSystemInfo() != null ? rfcEmail.getSystemInfo().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(rfcEmail.getNumRequest() != null ? rfcEmail.getNumRequest() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(rfcEmail.getStatus() != null ? rfcEmail.getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(rfcEmail.getUser().getFullName() != null ? rfcEmail.getUser().getFullName() : "")));
			}
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}",
						(rfcEmail.getOperator() != null ? rfcEmail.getOperator() : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {

				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");

				String strDate = dateFormat.format(rfcEmail.getRequestDate());

				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PWFUser toUser : rfcEmail.getNode().getUsers()) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
			}
			// Se notifica el usuario que lo solicito
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(rfcEmail.getUser().getEmail()));

			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailActorIncidence(PWFIncidence incidenceEmail, PEmailTemplate email) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(incidenceEmail.getSystem() != null ? incidenceEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(incidenceEmail.getStatus() != null ? incidenceEmail.getStatus().getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(incidenceEmail.getOperator() != null ? incidenceEmail.getOperator() : "")));
			}
			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));

			for (PAttentionGroup toUserAttention : incidenceEmail.getNode().getActors()) {
				for (PUser toUser : toUserAttention.getUserAttention()) {
					mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
				}

			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailNotify(PWFIncidence incidenceEmail, PEmailTemplate email, String user) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(incidenceEmail.getSystem() != null ? incidenceEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(incidenceEmail.getStatus() != null ? incidenceEmail.getStatus().getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}", (user != null ? user : "")));
			}

			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}", (user != null ? user : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				email.setHtml(email.getHtml().replace("{{updateAt}}",
						new SimpleDateFormat("dd/MM/YYYY HH:mm:ss").format(incidenceEmail.getUpdateDate().getTime())));
			}

			String temp;
			if (email.getHtml().contains("{{actors}}")) {
				temp = "<ul>";
				for (PAttentionGroup obj : incidenceEmail.getNode().getActors()) {
					for (PUser objUser : obj.getUserAttention()) {
						temp += "<li><b> " + objUser.getFullName() + "</b></li>";
					}
				}

				temp += "</ul>";
				email.setHtml(
						email.getHtml().replace("{{actors}}", (temp.equals("") ? "Sin actores definidos" : temp)));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PAttentionGroup toUserAttention : incidenceEmail.getNode().getUsers()) {
				for (PUser toUser : toUserAttention.getUserAttention()) {
					mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
				}
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailIncidence(PIncidence incidenceEmail, PEmailTemplate email) throws Exception {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		email = fillEmail(email, incidenceEmail);
		String body = email.getHtml();
		PEmailIncidence emailIncidence = new PEmailIncidence();
		emailIncidence.setMessage(body);
		emailIncidence.setSendDate(CommonUtils.getSystemTimestamp());
		emailIncidence.setIncidence(incidenceEmail);
		pemailIncidenceService.save(emailIncidence);
		body = Constant.getCharacterEmail(body);
		MimeMultipart mmp = MimeMultipart(body);
		mimeMessage.setContent(mmp);
		mimeMessage.setSubject(email.getSubject());
		mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
		mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
		for (String toUser : email.getTo().split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
		}
		String ccFinish = "";
		String cc = "";
		if (!((email.getCc() != null) ? email.getCc() : "").trim().equals("")) {
			cc = email.getCc();
			if (incidenceEmail.getSenders() == null) {

				ccFinish = email.getCc();
				String[] split3 = ccFinish.split(",");
				boolean verify = ArrayUtils.contains(split3, incidenceEmail.getEmail());
				if (!verify) {
					ccFinish = cc + "," + incidenceEmail.getEmail();
				}
			} else {
				if (incidenceEmail.getSenders().trim().equals("")) {
					ccFinish = email.getCc();
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, incidenceEmail.getEmail());
					if (!verify) {
						ccFinish = cc + "," + incidenceEmail.getEmail();
					}
				} else {

					String[] split = incidenceEmail.getSenders().split(",");
					String[] splitCC = cc.split(",");
					ccFinish = incidenceEmail.getSenders();
					for (int x = 0; splitCC.length > x; x++) {
						boolean verify = ArrayUtils.contains(split, splitCC[x]);
						if (!verify) {
							ccFinish = ccFinish + "," + splitCC[x];
						}
					}
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, incidenceEmail.getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + incidenceEmail.getEmail();
					}
				}

			}
		} else {

			if (incidenceEmail.getSenders() == null) {
				ccFinish = incidenceEmail.getUser().getEmail();
			} else {
				if (incidenceEmail.getSenders().trim().equals("")) {
					ccFinish = incidenceEmail.getUser().getEmail();
				} else {
					String[] split = incidenceEmail.getSenders().split(",");
					ccFinish = incidenceEmail.getSenders();
					boolean verify = ArrayUtils.contains(split, incidenceEmail.getEmail());
					if (!verify) {
						ccFinish = ccFinish + "," + incidenceEmail.getEmail();
					}

				}
			}
		}

		for (String ccUser : ccFinish.split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));

		}

		sendEmailUsingOAuth(mimeMessage);
	}

	private PEmailTemplate fillEmail(PEmailTemplate email, PIncidence incidenceEmail) {
		/* ------ body ------ */
		if (email.getHtml().contains("{{numTicket}}")) {
			email.setHtml(email.getHtml().replace("{{numTicket}}",
					(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
		}

		if (email.getHtml().contains("{{createFor}}")) {
			email.setHtml(email.getHtml().replace("{{createFor}}",
					(incidenceEmail.getCreateFor() != null ? incidenceEmail.getCreateFor() : "")));
		}

		if (email.getHtml().contains("{{detail}}")) {
			String detail = incidenceEmail.getDetail() != null ? incidenceEmail.getDetail() : "";
			detail = detail.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{detail}}", detail));
		}

		if (email.getHtml().contains("{{title}}")) {
			String title = incidenceEmail.getTitle() != null ? incidenceEmail.getTitle() : "";
			title = title.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{title}}", title));
		}

		if (email.getHtml().contains("{{result}}")) {
			String result = incidenceEmail.getResult() != null ? incidenceEmail.getResult() : "";
			result = result.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{result}}", result));
		}

		if (email.getHtml().contains("{{note}}")) {
			String note = incidenceEmail.getNote() != null ? incidenceEmail.getNote() : "";
			note = note.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{note}}", note));
		}

		if (email.getHtml().contains("{{message}}")) {
			String message = incidenceEmail.getMessage() != null ? incidenceEmail.getMessage()
					: "Sin mensaje adicional";
			message = message.replace("\n", "<br>");
			email.setHtml(email.getHtml().replace("{{message}}", message));
		}

		/* ------ Subject ------ */
		if (email.getSubject().contains("{{numTicket}}")) {
			email.setSubject(email.getSubject().replace("{{numTicket}}",
					(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
		}

		if (email.getSubject().contains("{{typeTicket}}")) {
			email.setSubject(email.getSubject().replace("{{typeTicket}}",
					(incidenceEmail.getTypeIncidence().getTypeIncidence().getCode() != null
							? incidenceEmail.getTypeIncidence().getTypeIncidence().getCode()
							: "")));
		}

		return email;
	}

	@Override
	public void sendMailIncidence(PWFIncidence incidenceEmail, PEmailTemplate email, String motive) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{systemName}}")) {
				email.setSubject(email.getSubject().replace("{{systemName}}",
						(incidenceEmail.getSystem() != null ? incidenceEmail.getSystem().getName() : "")));
			}
			// Se agrega el numero de release
			if (email.getSubject().contains("{{releaseNumber}}")) {
				email.setSubject(email.getSubject().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{releaseNumber}}")) {
				email.setHtml(email.getHtml().replace("{{releaseNumber}}",
						(incidenceEmail.getNumTicket() != null ? incidenceEmail.getNumTicket() : "")));
			}

			if (email.getHtml().contains("{{releaseStatus}}")) {
				email.setHtml(email.getHtml().replace("{{releaseStatus}}",
						(incidenceEmail.getStatus() != null ? incidenceEmail.getStatus().getStatus().getName() : "")));
			}
			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(incidenceEmail.getCreateFor() != null ? incidenceEmail.getCreateFor() : "")));
			}
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}",
						(incidenceEmail.getOperator() != null ? incidenceEmail.getOperator() : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {

				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");

				String strDate = dateFormat.format(incidenceEmail.getUpdateDate());
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			for (PAttentionGroup toUserAttention : incidenceEmail.getNode().getUsers()) {
				for (PUser toUser : toUserAttention.getUserAttention()) {
					mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser.getEmail()));
				}
			}
			// Se notifica el usuario que lo solicito
			mimeMessage.addRecipient(Message.RecipientType.CC,
					new InternetAddress(incidenceEmail.getUser().getEmail()));

			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void sendMailNotifyChangeStatus(String numRequest, String type, String name, String operator,
			Timestamp requestDate, UserLogin user, String senders, PEmailTemplate email, String subject, String motive,
			String note, String title, String emailUserRequest) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			// Se agrega el nombre del sistema
			if (email.getSubject().contains("{{subject}}")) {
				email.setSubject(email.getSubject().replace("{{subject}}", (subject != null ? subject : "")));
			}
			if (email.getHtml().contains("{{number}}")) {
				email.setHtml(email.getHtml().replace("{{number}}", (numRequest != null ? numRequest : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}", (operator != null ? operator : "")));
			}

			if (email.getHtml().contains("{{status}}")) {
				email.setHtml(email.getHtml().replace("{{status}}", (name != null ? name : "")));
			}

			if (email.getHtml().contains("{{type}}")) {
				email.setHtml(email.getHtml().replace("{{type}}", (type != null ? type : "")));
			}

			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}", (user != null ? user.getFullName() : "")));
			}
			if (email.getHtml().contains("{{note}}")) {
				email.setHtml(email.getHtml().replace("{{note}}", (note != "" ? note : "NA")));
			}

			if (email.getHtml().contains("{{title}}")) {
				email.setHtml(email.getHtml().replace("{{title}}", (title != "" ? title : "NA")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(requestDate);
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));

			String[] split = senders.split(",");

			boolean verify = ArrayUtils.contains(split, user.getEmail());
			if (!verify) {
				senders = senders + "," + user.getEmail();
			}

			String ccs = CommonUtils.combinedEmails(senders, email.getCc());
			ccs = CommonUtils.combinedEmails(ccs, email.getTo());
			for (String ccUser : ccs.split(",")) {
				if (!ccUser.equals(emailUserRequest))
					mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
			}

			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(emailUserRequest));
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void sendMailNotifyChangeStatusError(String typeError, String numRequest, String type, String statusName,
			String operator, Timestamp requestDate, UserLogin userLogin, String senders, PEmailTemplate email,
			String subject, String motive, String note, String title, String emailUserRequest) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			if (email.getSubject().contains("{{subject}}")) {
				email.setSubject(email.getSubject().replace("{{subject}}", (subject != null ? subject : "")));
			}

			if (email.getHtml().contains("{{number}}")) {
				email.setHtml(email.getHtml().replace("{{number}}", (numRequest != null ? numRequest : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}", (operator != null ? operator : "")));
			}

			if (email.getHtml().contains("{{status}}")) {
				email.setHtml(email.getHtml().replace("{{status}}", (statusName != null ? statusName : "")));
			}

			if (email.getHtml().contains("{{type}}")) {
				email.setHtml(email.getHtml().replace("{{type}}", (type != null ? type : "")));
			}

			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(
						email.getHtml().replace("{{userName}}", (userLogin != null ? userLogin.getFullName() : "")));
			}
			if (email.getHtml().contains("{{error}}")) {
				email.setHtml(email.getHtml().replace("{{error}}", (typeError != null ? typeError : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(requestDate);
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			if (email.getHtml().contains("{{note}}")) {
				email.setHtml(email.getHtml().replace("{{note}}", (note != "" ? note : "NA")));
			}

			if (email.getHtml().contains("{{title}}")) {
				email.setHtml(email.getHtml().replace("{{title}}", (title != "" ? title : "NA")));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));

			String[] split = senders.split(",");

			boolean verify = ArrayUtils.contains(split, userLogin.getEmail());
			if (!verify) {
				senders = senders + "," + userLogin.getEmail();
			}

			String ccs = CommonUtils.combinedEmails(senders, email.getCc());
			ccs = CommonUtils.combinedEmails(ccs, email.getTo());
			for (String ccUser : ccs.split(",")) {
				if (!ccUser.equals(emailUserRequest))
					mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
			}

			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(emailUserRequest));

			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void sendMailNotifyChangeUserIncidence(String numTicket, PUser userOperator, String motive,
			Timestamp systemDate, PUser newUser, PEmailTemplate email) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
			// ------------------Seccion del asunto del correo -------------------------- //
			if (email.getSubject().contains("{{ticket}}")) {
				email.setSubject(email.getSubject().replace("{{ticket}}", (numTicket != null ? numTicket : "")));
			}

			if (email.getHtml().contains("{{ticket}}")) {
				email.setHtml(email.getHtml().replace("{{ticket}}", (numTicket != null ? numTicket : "")));
			}
			// ------------------Seccion del cuerpo del correo -------------------------- //
			if (email.getHtml().contains("{{operator}}")) {
				email.setHtml(email.getHtml().replace("{{operator}}",
						(userOperator.getFullName() != null ? userOperator.getFullName() : "")));
			}

			if (email.getHtml().contains("{{userName}}")) {
				email.setHtml(email.getHtml().replace("{{userName}}",
						(newUser.getFullName() != null ? newUser.getFullName() : "")));
			}

			if (email.getHtml().contains("{{motive}}")) {
				email.setHtml(email.getHtml().replace("{{motive}}", (motive != null ? motive : "")));
			}

			if (email.getHtml().contains("{{updateAt}}")) {
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
				String strDate = dateFormat.format(systemDate);
				email.setHtml(email.getHtml().replace("{{updateAt}}", strDate));
			}

			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));

			// Se notifica el usuario que lo solicito
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(newUser.getEmail()));

			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public List<PEmailTemplate> findAll(Map<String, Object> columns, List<String> fetchs, Map<String, String> alias,
			Integer veri) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public PEmailTemplate getById(Integer id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void sendMail(PReleaseEditWithOutObjects release, PEmailTemplate email) throws MessagingException {
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");
		email = fillEmail(email, release);
		String body = email.getHtml();
		body = Constant.getCharacterEmail(body);
		MimeMultipart mmp = MimeMultipart(body);
		mimeMessage.setContent(mmp);
		mimeMessage.setSubject(email.getSubject());
		mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
		mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
		for (String toUser : email.getTo().split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
		}
		String ccFinish = "";
		String cc = "";
		if (!((email.getCc() != null) ? email.getCc() : "").trim().equals("")) {
			cc = email.getCc();
			if (release.getSenders() == null) {

				ccFinish = email.getCc();
				String[] split3 = ccFinish.split(",");
				boolean verify = ArrayUtils.contains(split3, release.getUser().getEmailAddress());
				if (!verify) {
					ccFinish = cc + "," + release.getUser().getEmailAddress();
				}
			} else {
				if (release.getSenders().trim().equals("")) {
					ccFinish = email.getCc();
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, release.getUser().getEmailAddress());
					if (!verify) {
						ccFinish = cc + "," + release.getUser().getEmailAddress();
					}
				} else {

					String[] split = release.getSenders().split(",");
					String[] splitCC = cc.split(",");
					ccFinish = release.getSenders();
					for (int x = 0; splitCC.length > x; x++) {
						boolean verify = ArrayUtils.contains(split, splitCC[x]);
						if (!verify) {
							ccFinish = ccFinish + "," + splitCC[x];
						}
					}
					String[] split3 = ccFinish.split(",");
					boolean verify = ArrayUtils.contains(split3, release.getUser().getEmailAddress());
					if (!verify) {
						ccFinish = ccFinish + "," + release.getUser().getEmailAddress();
					}
				}

			}
		} else {

			if (release.getSenders() == null) {
				ccFinish = release.getUser().getEmailAddress();
			} else {
				if (release.getSenders().trim().equals("")) {
					ccFinish = release.getUser().getEmailAddress();
				} else {
					String[] split = release.getSenders().split(",");
					ccFinish = release.getSenders();
					boolean verify = ArrayUtils.contains(split, release.getUser().getEmailAddress());
					if (!verify) {
						ccFinish = ccFinish + "," + release.getUser().getEmailAddress();
					}

				}
			}
		}

		String[] split = ccFinish.split(",");
		String[] splitTo = email.getTo().split(",");
		String ccUserFinal = "";
		for (String ccFinal : split) {

			boolean verify = ArrayUtils.contains(splitTo, ccFinal);
			if (!verify) {
				if (ccUserFinal.equals("")) {
					ccUserFinal = ccFinal;
				} else {
					ccUserFinal = ccUserFinal + "," + ccFinal;
				}
			} else {
				if (ccUserFinal.equals("")) {
					ccUserFinal = ccFinal;
				}
			}

		}

		for (String ccUser : ccUserFinal.split(",")) {
			mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(ccUser));
		}

		try {
			sendEmailUsingOAuth(mimeMessage);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public void sendMailNotifyTestBefore(PRequest requestUpt, PEmailTemplate email, String emailUser, String userName) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			mimeMessage.setHeader("Content-Type", "text/plain; charset=UTF-8");

			for (String toUser : email.getTo().split(",")) {
				mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(toUser));
			}
			if (email.getHtml().contains("{{dateRequest}}")) {
				email.setHtml(email.getHtml().replace("{{dateRequest}}",
						(new SimpleDateFormat("dd-MM-yyyy").format(new Date()) != null
								? new SimpleDateFormat("dd-MM-yyyy").format(new Date())
								: "")));
			}
			// ------------------Seccion del asunto del correo -------------------------- //
			if (email.getHtml().contains("{{codesoin}}")) {
				email.setHtml(email.getHtml().replace("{{codesoin}}",
						(requestUpt.getCode_soin() != null ? requestUpt.getCode_soin() : "")));
			}
			if (email.getHtml().contains("{{codeice}}")) {
				email.setHtml(email.getHtml().replace("{{codeice}}",
						(requestUpt.getCode_ice() != null ? requestUpt.getCode_ice() : "")));
			}
			if (email.getSubject().contains("{{proyectName}}")) {
				email.setSubject(email.getSubject().replace("{{proyectName}}",
						(requestUpt.getProyect().getDescription() != null ? requestUpt.getProyect().getDescription()
								: "")));
			}
			if (email.getHtml().contains("{{proyectName}}")) {
				email.setHtml(email.getHtml().replace("{{proyectName}}",
						(requestUpt.getProyect().getDescription() != null ? requestUpt.getProyect().getDescription()
								: "")));
			}
			if (email.getHtml().contains("{{leaderSoin}}")) {
				email.setHtml(email.getHtml().replace("{{leaderSoin}}",
						(requestUpt.getLeaderSoin() != null ? requestUpt.getLeaderSoin() : "")));
			}
			if (email.getHtml().contains("{{description}}")) {
				email.setHtml(email.getHtml().replace("{{description}}",
						(requestUpt.getDescription() != null ? requestUpt.getDescription() : "")));
			}
			if (email.getHtml().contains("{{user}}")) {
				email.setHtml(email.getHtml().replace("{{user}}", (userName != null ? userName : "")));
			}
			String body = email.getHtml();
			body = Constant.getCharacterEmail(body);
			MimeMultipart mmp = MimeMultipart(body);
			mimeMessage.setContent(mmp);
			mimeMessage.setSubject(email.getSubject());
			mimeMessage.setSender(new InternetAddress(envConfig.getEntry("mailUser")));
			mimeMessage.setFrom(new InternetAddress(envConfig.getEntry("mailUser")));
			PUserInfo managerUser=pUserInfoService.findUserInfoById(requestUpt.getUserManager());
			String emailManager = (managerUser != null) ? managerUser.getEmailAddress() : "";
			
			Set<String> ccSet = new HashSet<>();
			for (String ccUser : email.getCc().split(",")) {
				String trimmed = ccUser.trim();
				if (!trimmed.isEmpty() && ccSet.add(trimmed)) {
					mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(trimmed));
				}
			}
			
			if (ccSet.add(emailUser)) {
				mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(emailUser));
			}
			if (!emailManager.isEmpty() && ccSet.add(emailManager)) {
			    mimeMessage.addRecipient(Message.RecipientType.CC, new InternetAddress(emailManager));
			}
			try {
				sendEmailUsingOAuth(mimeMessage);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (AddressException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MessagingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public PEmailTemplate getByName(String name) {
		// TODO Auto-generated method stub
		return dao.getByName(name);
	}
}
