package com.soin.sgrm.model.pos;


import java.io.Serializable;
import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "TRANSITO_SESION")
public class PTrafficSession implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transito_sesion_seq")
	@SequenceGenerator(name = "transito_sesion_seq", sequenceName = "transito_sesion_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	
	@Column(name = "FECHA_CREACION")
	private Timestamp dateCreate;

	@Column(name = "FECHA_FINALIZACION")
	private Timestamp dateFinish;
	
	@Column(name = "RESPUESTA_SSH")
	private String answerSSH;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_SESION\"")
	private PBaseSession session;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_USUARIO\"")
	private PUser user;
	
	@Transient
	private int systemId;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getSystemId() {
		return systemId;
	}

	public void setSystemId(int systemId) {
		this.systemId = systemId;
	}

	public Timestamp getDateCreate() {
		return dateCreate;
	}

	public void setDateCreate(Timestamp dateCreate) {
		this.dateCreate = dateCreate;
	}

	public Timestamp getDateFinish() {
		return dateFinish;
	}

	public void setDateFinish(Timestamp dateFinish) {
		this.dateFinish = dateFinish;
	}

	public String getAnswerSSH() {
		return answerSSH;
	}

	public void setAnswerSSH(String answerSSH) {
		this.answerSSH = answerSSH;
	}

	public PBaseSession getSession() {
		return session;
	}

	public void setSession(PBaseSession session) {
		this.session = session;
	}

	public PUser getUser() {
		return user;
	}

	public void setUser(PUser user) {
		this.user = user;
	}
}
