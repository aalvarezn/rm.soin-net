package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeUsersDao;
import com.soin.sgrm.model.pos.PTypeUsers;

@Service("PTypeUsersService")
@Transactional("transactionManagerPos")
public class PTypeUsersServiceImpl implements PTypeUsersService{

	@Autowired
	PTypeUsersDao dao;
	
	@Override
	public PTypeUsers findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PTypeUsers findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeUsers> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PTypeUsers model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeUsers model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTypeUsers model) {
		dao.update(model);
	}
}
