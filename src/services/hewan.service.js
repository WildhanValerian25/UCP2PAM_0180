const { db } = require('../models');
const { Op } = require('sequelize');

// Ambil hanya field yang boleh diubah & yang benar-benar dikirim client
const FIELDS = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];
const pickFields = (payload = {}) => {
  const data = {};
  FIELDS.forEach((key) => {
    if (payload[key] !== undefined) data[key] = payload[key];
  });
  if (data.tanggal_lahir === '') data.tanggal_lahir = null;
  return data;
};

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pickFields(payload), { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(q) {
    const where = {};
    if (q && q.trim() !== '') {
      const keyword = `%${q.trim()}%`;
      where[Op.or] = [
        { nama: { [Op.like]: keyword } },
        { jenis: { [Op.like]: keyword } },
        { status: { [Op.like]: keyword } },
      ];
    }
    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(pickFields(payload), { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;