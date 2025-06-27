package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PCheckListAnswerReleaseDao;
import com.soin.sgrm.model.pos.PCheckListAnswerRelease;


@Transactional("transactionManagerPos")
@Service("PCheckListAnswerReleaseService")
public class PCheckListAnswerReleaseServiceImpl implements PCheckListAnswerReleaseService{

	@Autowired
	PCheckListAnswerReleaseDao dao;
	
	@Override
	public PCheckListAnswerRelease findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PCheckListAnswerRelease findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PCheckListAnswerRelease> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PCheckListAnswerRelease model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PCheckListAnswerRelease model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PCheckListAnswerRelease model) {
		dao.update(model);
	}

	@Override
	public PCheckListAnswerRelease findByIdReleaseAndCheck(Integer idRelease, Long idCheckList) {
		
		return dao.findByIdReleaseAndCheck(idRelease,idCheckList);
	}

	@Override
	public List<PCheckListAnswerRelease> findByIdRelease(Integer idRelease) {
		
		return dao.findByIdRelease(idRelease);
	}

	@Override
	public Boolean verificactionCheck(List<Long> listId, int idRelease) {
		
		return dao.verificactionCheck(listId,idRelease);
	}


}
