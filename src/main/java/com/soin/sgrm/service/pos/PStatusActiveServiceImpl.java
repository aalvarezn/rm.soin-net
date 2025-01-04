package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PStatusActiveDao;
import com.soin.sgrm.model.pos.PStatusActive;

@Service("PStatusActiveService")
@Transactional("transactionManagerPos")
public class PStatusActiveServiceImpl implements PStatusActiveService{

	@Autowired
	PStatusActiveDao dao;
	
	@Override
	public PStatusActive findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PStatusActive findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PStatusActive> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PStatusActive model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PStatusActive model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PStatusActive model) {
		dao.update(model);
	}
}
