package com.soin.sgrm.dao.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PCheckListAnswerRelease;

public interface PCheckListAnswerReleaseDao extends BaseDao<Long,  PCheckListAnswerRelease> {

	PCheckListAnswerRelease findByIdReleaseAndCheck(Integer idRelease, Long idCheckList);

	List<PCheckListAnswerRelease> findByIdRelease(Integer idRelease);

	Boolean verificactionCheck(List<Long> listId, int idRelease);

}
