package com.soin.sgrm.dao.pos;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PSystemUser;

@Repository
public class PBaseSessionDaoImpl extends  AbstractDao<Long, PBaseSession> implements PBaseSessionDao {

	@SuppressWarnings("unchecked")
	@Override
	public List<PBaseSession> listByUserOrderBySystem(Integer userId) {
	  return getSession()
	    .createCriteria(PBaseSession.class)
	    .createAlias("users", "u")
	    .createAlias("system", "sys")
	    .add(Restrictions.eq("u.id", userId))
	    // orden por system.id
	    .addOrder(Order.asc("sys.id"))
	    .list();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<PBaseSession> listBySystem(List<PSystemUser> systems) {
		List<Integer>listIdSystem =new ArrayList<Integer>();
		for(PSystemUser system: systems) {
			listIdSystem.add(system.getId());
		}
		return getSession()
			    .createCriteria(PBaseSession.class)
			   
			    .createAlias("system", "sys")
			    .add(Restrictions.in("sys.id", listIdSystem))
			    // orden por system.id
			    
			    .list();
	}
}
