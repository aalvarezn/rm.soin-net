package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.soin.sgrm.dao.pos.PCheckListDao;
import com.soin.sgrm.model.pos.PCheckList;


@Transactional("transactionManagerPos")
@Service("PCheckListService")
public class PCheckListServiceImpl implements PCheckListService{

	@Autowired
	PCheckListDao dao;
	
	@Override
	public PCheckList findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PCheckList findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PCheckList> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PCheckList model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PCheckList model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PCheckList model) {
		dao.update(model);
	}

	@Override
	public List<PCheckList> findAllByType(String type) {
		
		return dao.findAllByType(type);
	}


}
