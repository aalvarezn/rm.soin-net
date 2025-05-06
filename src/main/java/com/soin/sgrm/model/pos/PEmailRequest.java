package com.soin.sgrm.model.pos;

import java.util.List;

public class PEmailRequest {
	 public String to;
	    public String cc;
	    public String from;
	    public String subject;
	    public String html;
	    public List<PAttachment> attachments;
		public String getTo() {
			return to;
		}
		public void setTo(String to) {
			this.to = to;
		}
		public String getCc() {
			return cc;
		}
		public void setCc(String cc) {
			this.cc = cc;
		}
		public String getFrom() {
			return from;
		}
		public void setFrom(String from) {
			this.from = from;
		}
		public String getSubject() {
			return subject;
		}
		public void setSubject(String subject) {
			this.subject = subject;
		}
		public String getHtml() {
			return html;
		}
		public void setHtml(String html) {
			this.html = html;
		}
		public List<PAttachment> getAttachments() {
			return attachments;
		}
		public void setAttachments(List<PAttachment> attachments) {
			this.attachments = attachments;
		}
	
}
