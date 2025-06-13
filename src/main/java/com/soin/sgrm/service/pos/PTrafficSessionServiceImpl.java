package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTrafficSessionDao;
import com.soin.sgrm.model.pos.PTrafficSession;

@Service("PTrafficSessionService")
@Transactional("transactionManagerPos")
public class PTrafficSessionServiceImpl implements PTrafficSessionService{

	@Autowired
	PTrafficSessionDao dao;
	
	@Override
	public PTrafficSession findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PTrafficSession findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PTrafficSession> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PTrafficSession model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTrafficSession model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTrafficSession model) {
		dao.update(model);
	}

	@Override
	public PTrafficSession findByIdSessionAndUser(Long idSession, Integer idUser) {
		
		return dao.findByIdSessionAndUser(idSession,idUser);
	}



}
