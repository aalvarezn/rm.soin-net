package com.soin.sgrm.dao.pos;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PTrafficSession;

@Repository
public class PTrafficSessionDaoImpl extends  AbstractDao<Long, PTrafficSession> implements PTrafficSessionDao {

	@Override
	public PTrafficSession findByIdSessionAndUser(Long idSession, Integer idUser) {
		Criteria crit = getSession().createCriteria(PTrafficSession.class);
		crit.createAlias("user", "u");
	    crit.createAlias("session", "s");
		crit.add(Restrictions.eq("u.id", idUser));
		crit.add(Restrictions.eq("s.id", idSession));
		return (PTrafficSession) crit.uniqueResult();
	}

}
