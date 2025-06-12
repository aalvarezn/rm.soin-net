package com.soin.sgrm.model.pos;


import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soin.sgrm.exception.Sentry;

@Entity
@Table(name = "BASE_DE_SESIONES")
public class PBaseSession implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "basesesion_seq")
	@SequenceGenerator(name = "basesesion_seq", sequenceName = "basesesion_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	@Column(name = "OCI_BASTION")
	private String ociBastion;
	
	@Column(name = "OCI_TARGET_SOURCES")
	private String ociTargetSources;
	
	@Column(name = "PORT_SESION")
	private String portSession;
	
	@Column(name = "TIME_LIFE")
	private Integer timeLife;
	
	@Column(name = "PEM_KEY")
	private String pemKey;
	
	@Column(name = "DESC_SESION")
	private String description;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_SISTEMA\"")
	private PSystemInfo system;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SESIONES_USUARIO", joinColumns = {
			@JoinColumn(name = "\"ID_BASESESION\"") }, inverseJoinColumns = { @JoinColumn(name = "\"ID_USUARIO\"") })
	private Set<PUser> users = new HashSet<PUser>();
	
	
	@Transient
	private int systemId;
	@Transient
	List<Integer> usersId;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PSystemInfo getSystem() {
		return system;
	}

	public void setSystem(PSystemInfo system) {
		this.system = system;
	}

	public int getSystemId() {
		return systemId;
	}

	public void setSystemId(int systemId) {
		this.systemId = systemId;
	}

	public String getOciBastion() {
		return ociBastion;
	}

	public void setOciBastion(String ociBastion) {
		this.ociBastion = ociBastion;
	}

	public String getOciTargetSources() {
		return ociTargetSources;
	}

	public void setOciTargetSources(String ociTargetSources) {
		this.ociTargetSources = ociTargetSources;
	}

	public String getPortSession() {
		return portSession;
	}

	public void setPortSession(String portSession) {
		this.portSession = portSession;
	}

	public Integer getTimeLife() {
		return timeLife;
	}

	public void setTimeLife(Integer timeLife) {
		this.timeLife = timeLife;
	}

	public String getPemKey() {
		return pemKey;
	}

	public void setPemKey(String pemKey) {
		this.pemKey = pemKey;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Set<PUser> getUsers() {
		return users;
	}

	public void setUsers(Set<PUser> users) {
		this.users = users;
	}
	
	public String getUser() {
		for (PUser user : this.users) {
			return user.getFullName();
		}
		return null;
	}
	public List<Integer> getUsersId() {
		return usersId;
	}
 
	public void setUsersId(String usersId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Integer> jsonList = mapper.readValue(usersId, new TypeReference<List<Integer>>() {
			});
			this.usersId = jsonList;
		} catch (Exception e) {
			this.usersId = null;
			Sentry.capture(e, "users");
		}
	}
    public void checkUsersExists(Set<PUser> usersNews) {
		this.users.retainAll(usersNews);
		// Agrego los nuevos usuarios
		for (PUser user : usersNews) {
			if (!existUsers(user.getId())) {
				this.users.add(user);
			}
		}
	}
   public boolean existUsers(Integer id) {
		for (PUser user : this.users) {
			if (user.getId() == id) {
				return true;
			}
		}
		return false;
	}
		
}
