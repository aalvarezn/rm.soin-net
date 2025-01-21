package com.soin.sgrm.dao.pos;

import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PButtonInfraFunction;

@Repository
public class PButtonInfraFunctionDaoImpl extends  AbstractDao<Long, PButtonInfraFunction> implements PButtonInfraFunctionDao{

	@SuppressWarnings("unchecked")
	public List<PButtonInfraFunction> listButtons(Long id){
    return getSession().createCriteria(PButtonInfraFunction.class)
    		.createAlias("button","button")
    		.add(Restrictions.eq("button.id", id))
    		.list();
	}

}
