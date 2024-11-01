package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PTypeChange;

@Repository
public class PTypeChangeDaoImpl extends AbstractDao<Long, PTypeChange> implements PTypeChangeDao{

	@Autowired
	@Qualifier("sessionFactoryPos")
	private SessionFactory sessionFactory;

	@SuppressWarnings("unchecked")
	@Override
	public List<PTypeChange> listWithOut() {
		Criteria crit = sessionFactory.getCurrentSession().createCriteria(PTypeChange.class);
		crit.add(Restrictions.ne("name", "Estándar"));
		return crit.list();
	}

}
