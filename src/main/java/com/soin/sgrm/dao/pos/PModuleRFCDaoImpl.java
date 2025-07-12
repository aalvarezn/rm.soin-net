package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PModuleRFC;


@Repository
public class PModuleRFCDaoImpl extends AbstractDao<Long, PModuleRFC> implements PModuleRFCDao {

	@Override
	public void deleteAllByRFC(Long id) {
		 Criteria crit = getSession().createCriteria(PModuleRFC.class);
		    crit.createAlias("rfc", "rfc");
		    crit.add(Restrictions.eq("rfc.id", id));
		    
		    @SuppressWarnings("unchecked")
		    List<PModuleRFC> modules = crit.list();
		    
		    for (PModuleRFC module : modules) {
		        getSession().delete(module);
		    }
	}

	@Override
	public boolean verificationRegisterRFC(Long rfcId, Long moduleId, Long processId) {
		Criteria crit = getSession().createCriteria(PModuleRFC.class);
		crit.createAlias("rfc", "rfc");
		crit.createAlias("module", "module");
		crit.createAlias("process", "process");
		crit.add(Restrictions.eq("rfc.id", rfcId));
		crit.add(Restrictions.eq("module.id", moduleId));
		crit.add(Restrictions.eq("process.id", processId));
		crit.setMaxResults(1); 
	    return !crit.list().isEmpty();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<PModuleRFC> findByIdRFC(Long id) {
		Criteria crit = getSession().createCriteria(PModuleRFC.class);
		crit.createAlias("rfc", "rfc");
		crit.add(Restrictions.eq("rfc.id", id));
		return crit.list();
	}

}
								