package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PCheckList;

@Repository
public class PCheckListDaoImpl extends AbstractDao<Long, PCheckList> implements PCheckListDao {

	@SuppressWarnings("unchecked")
	@Override
	public List<PCheckList> findAllByType(String type) {
		Criteria crit = getSession().createCriteria(PCheckList.class);
		crit.createAlias("typeVerification", "typeVerification");
		crit.add(Restrictions.eq("typeVerification.name", type));
		return  crit.list();
	}

}
								