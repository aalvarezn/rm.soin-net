package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeChangeR5Dao;
import com.soin.sgrm.model.pos.PTypeChangeR5;


@Transactional("transactionManagerPos")
@Service("PTypeChangeR5")
public class PTypeChangeR5ServiceImpl implements PTypeChangeR5Service  {
	
	@Autowired 
	PTypeChangeR5Dao dao;
	
	@Override
	public PTypeChangeR5 findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PTypeChangeR5 findByKey(String name, String value) {
		
		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeChangeR5> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PTypeChangeR5 model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeChangeR5 model=findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTypeChangeR5 model) {
		dao.update(model);
	}


}
