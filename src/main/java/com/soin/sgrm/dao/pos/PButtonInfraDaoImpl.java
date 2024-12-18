package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PButtonInfraFunction;

@Repository
public class PButtonInfraDaoImpl extends  AbstractDao<Long, PButtonInfra> implements PButtonInfraDao{

	@SuppressWarnings("unchecked")
	public List<PButtonInfra> listCodeSiges(Integer id){
    return getSession().createCriteria(PButtonInfra.class)
    		.createAlias("system","systems")
    		.add(Restrictions.eq("systems.id", id))
    		.list();
	}

	@Override
	public boolean checkUniqueCode(String codeSiges) {
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.add(Restrictions.eq("codeSiges", codeSiges));
		crit.setProjection(Projections.rowCount());
	    Long count = (Long) crit.uniqueResult();
	    return count == 0;
	}
	@Override
	public boolean veryUpdateSigesCode(Long id, String codeSiges) {
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.add(Restrictions.eq("codeSiges", codeSiges));
		crit.add(Restrictions.eq("id", id));
		crit.setProjection(Projections.rowCount());
	    Long count = (Long) crit.uniqueResult();
	    return count == 1;
	}

	@Override
	public boolean veryUpdateSigesCodeDif(Long id, String codeSiges) {
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.add(Restrictions.eq("codeSiges", codeSiges));
		crit.add(Restrictions.ne("id", id));
		crit.setProjection(Projections.rowCount());
	    Long count = (Long) crit.uniqueResult();
	    return count > 0;
	}

	@Override
	public boolean existsBySystemId(Integer systemId) {
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.createAlias("system","systems");
		crit.add(Restrictions.eq("system.id", systemId));
		crit.setProjection(Projections.rowCount());
	    Long count = (Long) crit.uniqueResult();
		return count > 0;
	}

	@Override
	public boolean existsBySystemIdandId(Long sId, Integer systemId) {
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.createAlias("system","systems");
		crit.add(Restrictions.eq("system.id", systemId));
		crit.add(Restrictions.ne("id", sId));
		crit.setProjection(Projections.rowCount());
	    Long count = (Long) crit.uniqueResult();
		return !(count > 0);
	}
	

	@SuppressWarnings("unchecked")
	@Override
	public List<PButtonInfra> listOrderBySystem(List<Integer> idsSystem) {
		return getSession().createCriteria(PButtonInfra.class)
		        .createAlias("system", "systems")
		        .add(Restrictions.in("system.id", idsSystem))
		        .addOrder(Order.asc("system.id")) 
		        .list();
	}

	@Override
	public PButtonInfra findByFunction(String function) {
		
		Criteria crit = getSession().createCriteria(PButtonInfra.class);
		crit.add(Restrictions.or(
			    Restrictions.eq("buttonOn", function),
			    Restrictions.eq("buttonOff", function)
			));
		return (PButtonInfra) crit.uniqueResult();
		
	}

	@Override
	public Boolean validateButtonsHuawei() {
        Criteria crit = getSession().createCriteria(PButtonInfra.class);
        crit.add(Restrictions.eq("type", "HUAWEII"));
        crit.add(Restrictions.eq("status", "3"));
        crit.setProjection(Projections.rowCount());
        Long count = (Long) crit.uniqueResult();
        return count != null && count > 1;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<PButtonInfra> getButtonsHuaweii() {
		 List<PButtonInfra> resultList = null;
        Criteria crit = getSession().createCriteria(PButtonInfra.class);
        crit.add(Restrictions.eq("type", "HUAWEII"));
        crit.add(Restrictions.eq("status", "3"));
        resultList = crit.list();
        return resultList;
	}


}
