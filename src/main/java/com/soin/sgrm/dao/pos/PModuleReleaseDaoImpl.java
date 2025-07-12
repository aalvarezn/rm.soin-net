package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PCheckListAnswerRelease;
import com.soin.sgrm.model.pos.PModuleOperation;
import com.soin.sgrm.model.pos.PModuleRelease;


@Repository
public class PModuleReleaseDaoImpl extends AbstractDao<Long, PModuleRelease> implements PModuleReleaseDao {

	@SuppressWarnings("unchecked")
	@Override
	public List<PModuleRelease> findByIdRelease(Integer idRelease) {
		Criteria crit = getSession().createCriteria(PModuleRelease.class);
		crit.createAlias("release", "release");
		crit.add(Restrictions.eq("release.id", idRelease));
		return crit.list();
	}

	@Override
	public void deleteAllByRelease(Integer id) {
		  Criteria crit = getSession().createCriteria(PModuleRelease.class);
		    crit.createAlias("release", "release");
		    crit.add(Restrictions.eq("release.id", id));
		    
		    @SuppressWarnings("unchecked")
		    List<PModuleRelease> modules = crit.list();
		    
		    for (PModuleRelease module : modules) {
		        getSession().delete(module);
		    }
	}

	@Override
	public boolean verificationRegister(Integer releaseId, Long moduleId, Long processId) {
		Criteria crit = getSession().createCriteria(PModuleRelease.class);
		crit.createAlias("release", "release");
		crit.createAlias("module", "module");
		crit.createAlias("process", "process");
		crit.add(Restrictions.eq("release.id", releaseId));
		crit.add(Restrictions.eq("module.id", moduleId));
		crit.add(Restrictions.eq("process.id", processId));
		crit.setMaxResults(1); 
	    return !crit.list().isEmpty();

	}

}
								