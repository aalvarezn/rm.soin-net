package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PCheckListAnswerRelease;

@Repository
public class PCheckListAnswerReleaseDaoImpl extends AbstractDao<Long,  PCheckListAnswerRelease> implements  PCheckListAnswerReleaseDao {

	@Override
	public PCheckListAnswerRelease findByIdReleaseAndCheck(Integer idRelease, Long idCheckList) {
		Criteria crit = getSession().createCriteria(PCheckListAnswerRelease.class);
		crit.createAlias("checkList", "checkList");
		crit.createAlias("release", "release");
		crit.add(Restrictions.eq("release.id", idRelease));
		crit.add(Restrictions.eq("checkList.id", idCheckList));
		return (PCheckListAnswerRelease) crit.uniqueResult();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<PCheckListAnswerRelease> findByIdRelease(Integer idRelease) {
		Criteria crit = getSession().createCriteria(PCheckListAnswerRelease.class);
	
		crit.createAlias("release", "release");
		crit.add(Restrictions.eq("release.id", idRelease));
		return  crit.list();
	}

	@Override
	public Boolean verificactionCheck(List<Long> listId, int idRelease) {
		if (listId == null || listId.isEmpty()) {
			return true;
		}
		Criteria crit = getSession().createCriteria(PCheckListAnswerRelease.class);
		crit.createAlias("checkList", "checkList");
		crit.createAlias("release", "release");
		crit.add(Restrictions.eq("release.id", idRelease));
		crit.add(Restrictions.in("checkList.id", listId));
		crit.setProjection(Projections.countDistinct("checkList.id"));

		Long count = (Long) crit.uniqueResult();

		return count != null && count == listId.size();
	}

}
								