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

import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "BITACORA_ACCIONBOTON")
public class PButtonInfraLog implements Serializable{
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bitacora_accionboton_seq")
	@SequenceGenerator(name = "bitacora_accionboton_seq", sequenceName = "bitacora_accionboton_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_BOTONINFRA\"", nullable = true)
	private PButtonInfra pbutton;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_ACCION\"", nullable = true)
	private PButtonInfraFunction buttonAction;


	@Column(name = "NOMBRE")
	private String name;

	@Column(name = "USUARIO")
	private String userName;
	
	@Column(name = "MENSAJE")
	private String message;
	
	
	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "ACTUALIZACION")
	private Timestamp updateDate;


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PButtonInfra getPbutton() {
		return pbutton;
	}

	public void setPbutton(PButtonInfra pbutton) {
		this.pbutton = pbutton;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Timestamp getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Timestamp updateDate) {
		this.updateDate = updateDate;
	}

	public PButtonInfraFunction getButtonAction() {
		return buttonAction;
	}

	public void setButtonAction(PButtonInfraFunction buttonAction) {
		this.buttonAction = buttonAction;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	
}
