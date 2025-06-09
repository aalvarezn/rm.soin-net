package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.SigesDao;
import com.soin.sgrm.dao.pos.PSigesDao;
import com.soin.sgrm.dao.pos.PStatusButtonDao;
import com.soin.sgrm.model.Siges;
import com.soin.sgrm.model.pos.PSiges;
import com.soin.sgrm.model.pos.PStatusButton;

@Service("PStatusButtonService")
@Transactional("transactionManagerPos")
public class PStatusButtonServiceImpl implements PStatusButtonService{

	@Autowired
	PStatusButtonDao dao;
	
	@Override
	public PStatusButton findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PStatusButton findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PStatusButton> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PStatusButton model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PStatusButton model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PStatusButton model) {
		dao.update(model);
	}
}
