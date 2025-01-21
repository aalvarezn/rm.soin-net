package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PStatusUserDao;
import com.soin.sgrm.model.pos.PStatusUsers;

@Service("PStatusUsersService")
@Transactional("transactionManagerPos")
public class PStatusUserServiceImpl implements PStatusUserService{

	@Autowired
	PStatusUserDao dao;
	
	@Override
	public PStatusUsers findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PStatusUsers findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PStatusUsers> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PStatusUsers model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PStatusUsers model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PStatusUsers model) {
		dao.update(model);
	}






}
